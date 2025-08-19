package co.dn5.snailjet.app.snailcore

expect fun toBase64(ba: ByteArray): String

typealias Inches = Double

class SnailcoreBitmapSize(var width: Int, var height: Int): MakesProps {

    fun aspect() = width.toFloat() / height.toFloat()

    override fun toProps(ps: PropsSerializer) {
        ps.put("width", width)
        ps.put("height", height)
    }
}

interface SnailcoreBitmap {
    fun toPngBase64(): String?
    fun toJpgBase64(quality: Int): String?
    fun size(): SnailcoreBitmapSize?
}

class SnailcoreVec2(var x: Float, var y: Float): MakesProps {
    override fun toProps(ps: PropsSerializer) {
        ps.put("x", x.toDouble())
        ps.put("y", y.toDouble())
    }
}

class SnailcoreFrontImageTransform(var upperLeft: SnailcoreVec2 = SnailcoreVec2(0F, 0F), var scale: Float = 1F): MakesProps {
    override fun toProps(ps: PropsSerializer) {
        ps.put("upperLeft", upperLeft)
        ps.put("scale", scale.toDouble())
    }
}

abstract class PostcardOrder(val nativeServices: NativeServicesProvider): MakesProps {

    abstract fun frontImage(): SnailcoreBitmap?
    abstract fun frontRender(): SnailcoreBitmap?
    abstract fun tryNoteFits(): Boolean?
    abstract fun renderFront()
    abstract fun renderBack(renderToAddressPreview: Boolean = false): SnailcoreBitmap?

    lateinit var id: String
    var toAddresses: ArrayList<AnnotatedPostalAddress> = arrayListOf()
    fun abbreviatedToAddresses() = toAddresses.map { it.address.shortText() }.toTypedArray()

    var note: String = ""
    var quoteCents: Int? = null

    val product = Pricing.FourBySix()
    var frontOrientation = "landscape"
    fun frontPixelSize() = if (frontOrientation == "landscape")
        SnailcoreBitmapSize(
            postcardBleedPixelWidth,
            postcardBleedPixelHeight
        ) else SnailcoreBitmapSize(
            postcardBleedPixelHeight,
            postcardBleedPixelWidth
        )

    fun noteIsNotEmpty() = note.isNotEmpty()

    var frontImageTransform = SnailcoreFrontImageTransform()

    init {
        changeToNewId()
    }

    var noteFitsLastValue:Boolean = true
    private fun noteFits(): Boolean {
        val newValue = tryNoteFits()
        if(newValue != null) {
            noteFitsLastValue = newValue
        }
        return noteFitsLastValue
    }

    override fun toProps(ps: PropsSerializer) {
        ps.put("frontOrientation", frontOrientation)
        ps.put("frontPixelSize", frontPixelSize())
        ps.put("frontImageTransform", frontImageTransform)
        ps.put("pickedFrontImage", frontImage() != null)
        val myFrontImage = frontImage()
        if(myFrontImage != null) {
            ps.put("frontImageSize", myFrontImage.size())
        }
        ps.put("note", note)
        ps.put("noteFits", noteFits())

        val quoteCents = quoteCents
        ps.put("quoteCents", quoteCents)
    }

    private fun renderFrontJpgBase64(): String? {
        renderFront()
        return frontRender()?.toJpgBase64(90)
    }
    private fun renderBackPngBase64(): String? {
        return renderBack()?.toPngBase64()
    }

    fun jobBitmaps(): JobBitmaps? {
        val front = renderFrontJpgBase64()
        val back = renderBackPngBase64()
        return if(front == null || back == null) {
            null
        }
        else {
            JobBitmaps(
                TypedString("base64jpg", front),
                TypedString("base64png", back)
            )
        }
    }

    fun changeToNewId() {
        id = nativeServices.randomUUID()
    }

    fun toAddressesAreAllValid(): Boolean = toAddresses.all { address -> address.isValid() }
}