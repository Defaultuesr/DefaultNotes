package com.defaultnotes.app.model

/**
 * A tiny dependency-free ZIP reader/writer used by the local Office engine.
 * Writing uses STORED entries (valid ZIP, accepted by Office/WPS/Preview);
 * reading supports both STORED and raw DEFLATE so existing .docx/.xlsx/.pptx
 * files can be opened.
 */
internal data class ZipEntry(val name: String, val bytes: ByteArray)

internal object ZipCodec {
    private const val LOCAL_SIG = 0x04034b50
    private const val CENTRAL_SIG = 0x02014b50
    private const val EOCD_SIG = 0x06054b50

    fun read(input: ByteArray): Map<String, ByteArray> {
        if (input.size < 22) throw IllegalArgumentException("不是有效的 ZIP 文件")
        var eocd = -1
        val min = maxOf(0, input.size - 65_557)
        for (i in input.size - 22 downTo min) {
            if (input.u32(i) == EOCD_SIG) {
                eocd = i
                break
            }
        }
        if (eocd < 0) throw IllegalArgumentException("找不到 ZIP 目录")
        val count = input.u16(eocd + 10)
        val cdOffset = input.u32(eocd + 16)
        if (count == 0xFFFF || cdOffset < 0) throw IllegalArgumentException("暂不支持 ZIP64 文件")
        val result = LinkedHashMap<String, ByteArray>(count)
        var p = cdOffset
        repeat(count) {
            if (p + 46 > input.size || input.u32(p) != CENTRAL_SIG) {
                throw IllegalArgumentException("ZIP 目录损坏")
            }
            val method = input.u16(p + 10)
            val compSize = input.u32(p + 20)
            val uncompSize = input.u32(p + 24)
            val nameLen = input.u16(p + 28)
            val extraLen = input.u16(p + 30)
            val commentLen = input.u16(p + 32)
            val localOffset = input.u32(p + 42)
            if (compSize < 0 || uncompSize < 0 || localOffset < 0) {
                throw IllegalArgumentException("ZIP 条目大小无效")
            }
            val name = input.decodeToString(p + 46, p + 46 + nameLen)
            if (localOffset + 30 > input.size || input.u32(localOffset) != LOCAL_SIG) {
                throw IllegalArgumentException("ZIP 本地文件头损坏")
            }
            val localNameLen = input.u16(localOffset + 26)
            val localExtraLen = input.u16(localOffset + 28)
            val dataStart = localOffset + 30 + localNameLen + localExtraLen
            if (dataStart + compSize > input.size) throw IllegalArgumentException("ZIP 数据不完整")
            val compressed = input.copyOfRange(dataStart, dataStart + compSize)
            val data = when (method) {
                0 -> compressed
                8 -> Inflater.inflate(compressed)
                else -> throw IllegalArgumentException("不支持的 ZIP 压缩方式：$method")
            }
            result[name] = data
            p += 46 + nameLen + extraLen + commentLen
        }
        return result
    }

    fun write(entries: List<ZipEntry>): ByteArray {
        val out = ByteBuilder()
        val offsets = IntArray(entries.size)
        val crcs = LongArray(entries.size)
        entries.forEachIndexed { index, entry ->
            val name = entry.name.encodeToByteArray()
            val crc = crc32(entry.bytes)
            crcs[index] = crc
            offsets[index] = out.size
            out.u32(LOCAL_SIG.toLong())
            out.u16(20)
            out.u16(0x0800)
            out.u16(0)
            out.u16(0)
            out.u16(0x0021)
            out.u32(crc)
            out.u32(entry.bytes.size.toLong())
            out.u32(entry.bytes.size.toLong())
            out.u16(name.size)
            out.u16(0)
            out.bytes(name)
            out.bytes(entry.bytes)
        }
        val cdStart = out.size
        entries.forEachIndexed { index, entry ->
            val name = entry.name.encodeToByteArray()
            out.u32(CENTRAL_SIG.toLong())
            out.u16(20)
            out.u16(20)
            out.u16(0x0800)
            out.u16(0)
            out.u16(0)
            out.u16(0x0021)
            out.u32(crcs[index])
            out.u32(entry.bytes.size.toLong())
            out.u32(entry.bytes.size.toLong())
            out.u16(name.size)
            out.u16(0)
            out.u16(0)
            out.u16(0)
            out.u16(0)
            out.u32(0)
            out.u32(offsets[index].toLong())
            out.bytes(name)
        }
        val cdSize = out.size - cdStart
        out.u32(EOCD_SIG.toLong())
        out.u16(0)
        out.u16(0)
        out.u16(entries.size)
        out.u16(entries.size)
        out.u32(cdSize.toLong())
        out.u32(cdStart.toLong())
        out.u16(0)
        return out.toByteArray()
    }

    private val crcTable: IntArray = IntArray(256) { n ->
        var c = n
        repeat(8) {
            c = if (c and 1 != 0) 0xEDB88320.toInt() xor (c ushr 1) else c ushr 1
        }
        c
    }

    private fun crc32(bytes: ByteArray): Long {
        var crc = -1
        for (b in bytes) {
            crc = crcTable[(crc xor b.toInt()) and 0xFF] xor (crc ushr 8)
        }
        return crc.inv().toLong() and 0xFFFFFFFFL
    }

    private fun ByteArray.u16(offset: Int): Int =
        (this[offset].toInt() and 0xFF) or ((this[offset + 1].toInt() and 0xFF) shl 8)

    private fun ByteArray.u32(offset: Int): Int =
        (this[offset].toInt() and 0xFF) or
            ((this[offset + 1].toInt() and 0xFF) shl 8) or
            ((this[offset + 2].toInt() and 0xFF) shl 16) or
            ((this[offset + 3].toInt() and 0xFF) shl 24)
}

private class ByteBuilder(initial: Int = 4096) {
    private var data = ByteArray(initial)
    var size: Int = 0
        private set

    private fun ensure(extra: Int) {
        if (size + extra <= data.size) return
        var next = data.size * 2
        while (next < size + extra) next *= 2
        data = data.copyOf(next)
    }

    fun u16(value: Int) {
        ensure(2)
        data[size++] = (value and 0xFF).toByte()
        data[size++] = ((value ushr 8) and 0xFF).toByte()
    }

    fun u32(value: Long) {
        ensure(4)
        data[size++] = (value and 0xFF).toByte()
        data[size++] = ((value ushr 8) and 0xFF).toByte()
        data[size++] = ((value ushr 16) and 0xFF).toByte()
        data[size++] = ((value ushr 24) and 0xFF).toByte()
    }

    fun bytes(value: ByteArray) {
        ensure(value.size)
        value.copyInto(data, size)
        size += value.size
    }

    fun toByteArray(): ByteArray = data.copyOf(size)
}

private class ByteList(initial: Int = 4096) {
    private var data = ByteArray(initial)
    var size: Int = 0
        private set

    fun add(value: Int) {
        if (size == data.size) data = data.copyOf(data.size * 2)
        data[size++] = value.toByte()
    }

    operator fun get(index: Int): Int = data[index].toInt() and 0xFF

    fun toByteArray(): ByteArray = data.copyOf(size)
}

private class BitReader(private val data: ByteArray) {
    private var bytePos = 0
    private var bitBuf = 0
    private var bitCount = 0

    fun bits(count: Int): Int {
        if (count == 0) return 0
        while (bitCount < count) {
            if (bytePos >= data.size) throw IllegalArgumentException("DEFLATE 数据不完整")
            bitBuf = bitBuf or ((data[bytePos++].toInt() and 0xFF) shl bitCount)
            bitCount += 8
        }
        val result = bitBuf and ((1 shl count) - 1)
        bitBuf = bitBuf ushr count
        bitCount -= count
        return result
    }

    fun alignToByte() {
        val skip = bitCount % 8
        if (skip > 0) {
            bitBuf = bitBuf ushr skip
            bitCount -= skip
        }
        bytePos -= bitCount / 8
        bitBuf = 0
        bitCount = 0
    }
}

private class HuffmanTree(lengths: IntArray) {
    private val tables: Array<HashMap<Int, Int>?> = arrayOfNulls(16)

    init {
        val counts = IntArray(16)
        lengths.forEach { if (it > 0) counts[it]++ }
        val nextCode = IntArray(16)
        var code = 0
        for (bits in 1..15) {
            code = (code + counts[bits - 1]) shl 1
            nextCode[bits] = code
        }
        lengths.forEachIndexed { symbol, length ->
            if (length > 0) {
                val table = tables[length] ?: HashMap<Int, Int>().also { tables[length] = it }
                table[nextCode[length]++] = symbol
            }
        }
    }

    fun decode(reader: BitReader): Int {
        var code = 0
        for (length in 1..15) {
            code = (code shl 1) or reader.bits(1)
            tables[length]?.get(code)?.let { return it }
        }
        throw IllegalArgumentException("DEFLATE 编码无效")
    }
}

private object Inflater {
    private val lengthBase = intArrayOf(
        3, 4, 5, 6, 7, 8, 9, 10, 11, 13, 15, 17, 19, 23, 27, 31,
        35, 43, 51, 59, 67, 83, 99, 115, 131, 163, 195, 227, 258,
    )
    private val lengthExtra = intArrayOf(
        0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 2, 2, 2, 2,
        3, 3, 3, 3, 4, 4, 4, 4, 5, 5, 5, 5, 0,
    )
    private val distBase = intArrayOf(
        1, 2, 3, 4, 5, 7, 9, 13, 17, 25, 33, 49, 65, 97, 129, 193,
        257, 385, 513, 769, 1025, 1537, 2049, 3073, 4097, 6145, 8193, 12289, 16385, 24577,
    )
    private val distExtra = intArrayOf(
        0, 0, 0, 0, 1, 1, 2, 2, 3, 3, 4, 4, 5, 5, 6, 6,
        7, 7, 8, 8, 9, 9, 10, 10, 11, 11, 12, 12, 13, 13,
    )
    private val codeLengthOrder = intArrayOf(
        16, 17, 18, 0, 8, 7, 9, 6, 10, 5, 11, 4, 12, 3, 13, 2, 14, 1, 15,
    )

    fun inflate(input: ByteArray): ByteArray {
        val reader = BitReader(input)
        val out = ByteList()
        var finalBlock = false
        while (!finalBlock) {
            finalBlock = reader.bits(1) == 1
            when (val type = reader.bits(2)) {
                0 -> {
                    reader.alignToByte()
                    val len = reader.bits(16)
                    val nlen = reader.bits(16)
                    if ((len xor 0xFFFF) != nlen) throw IllegalArgumentException("DEFLATE 存储块损坏")
                    repeat(len) { out.add(reader.bits(8)) }
                }

                1 -> {
                    val litLengths = IntArray(288) { i ->
                        when {
                            i <= 143 -> 8
                            i <= 255 -> 9
                            i <= 279 -> 7
                            else -> 8
                        }
                    }
                    inflateBlock(reader, out, HuffmanTree(litLengths), HuffmanTree(IntArray(32) { 5 }))
                }

                2 -> {
                    val hlit = reader.bits(5) + 257
                    val hdist = reader.bits(5) + 1
                    val hclen = reader.bits(4) + 4
                    val codeLengths = IntArray(19)
                    repeat(hclen) { codeLengths[codeLengthOrder[it]] = reader.bits(3) }
                    val codeTree = HuffmanTree(codeLengths)
                    val lengths = IntArray(hlit + hdist)
                    var index = 0
                    while (index < lengths.size) {
                        when (val symbol = codeTree.decode(reader)) {
                            in 0..15 -> lengths[index++] = symbol
                            16 -> {
                                if (index == 0) throw IllegalArgumentException("DEFLATE 重复长度无效")
                                val previous = lengths[index - 1]
                                val repeat = 3 + reader.bits(2)
                                if (index + repeat > lengths.size) throw IllegalArgumentException("DEFLATE 长度溢出")
                                repeat(repeat) { lengths[index++] = previous }
                            }

                            17 -> {
                                val repeat = 3 + reader.bits(3)
                                if (index + repeat > lengths.size) throw IllegalArgumentException("DEFLATE 长度溢出")
                                repeat(repeat) { lengths[index++] = 0 }
                            }

                            18 -> {
                                val repeat = 11 + reader.bits(7)
                                if (index + repeat > lengths.size) throw IllegalArgumentException("DEFLATE 长度溢出")
                                repeat(repeat) { lengths[index++] = 0 }
                            }

                            else -> throw IllegalArgumentException("DEFLATE 码长无效")
                        }
                    }
                    val litTree = HuffmanTree(lengths.copyOfRange(0, hlit))
                    val distTree = HuffmanTree(lengths.copyOfRange(hlit, hlit + hdist))
                    inflateBlock(reader, out, litTree, distTree)
                }

                else -> throw IllegalArgumentException("DEFLATE 块类型无效：$type")
            }
        }
        return out.toByteArray()
    }

    private fun inflateBlock(
        reader: BitReader,
        out: ByteList,
        litTree: HuffmanTree,
        distTree: HuffmanTree,
    ) {
        while (true) {
            val symbol = litTree.decode(reader)
            when {
                symbol < 256 -> out.add(symbol)
                symbol == 256 -> return
                else -> {
                    val lengthIndex = symbol - 257
                    if (lengthIndex !in lengthBase.indices) throw IllegalArgumentException("DEFLATE 长度码无效")
                    val length = lengthBase[lengthIndex] + reader.bits(lengthExtra[lengthIndex])
                    val distSymbol = distTree.decode(reader)
                    if (distSymbol !in distBase.indices) throw IllegalArgumentException("DEFLATE 距离码无效")
                    val distance = distBase[distSymbol] + reader.bits(distExtra[distSymbol])
                    if (distance > out.size) throw IllegalArgumentException("DEFLATE 距离超出输出范围")
                    val start = out.size - distance
                    repeat(length) { out.add(out[start + it]) }
                }
            }
        }
    }
}
