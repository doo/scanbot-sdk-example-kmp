package io.scanbot.sdk.example.kmp.doc_code_snippets.straightening

import io.scanbot.sdk.kmp.ScanbotSDK
import io.scanbot.sdk.kmp.documentscanner.DocumentStraighteningMode
import io.scanbot.sdk.kmp.documentscanner.DocumentStraighteningParameters
import io.scanbot.sdk.kmp.documentscanner.DocumentStraighteningResult
import io.scanbot.sdk.kmp.documentscanner.PartiallyVisibleDocumentsHandlingMode
import io.scanbot.sdk.kmp.geometry.PointF
import io.scanbot.sdk.kmp.image.ImageRef

fun straighteningImageWithPriorCorners(
    imageRef: ImageRef,
    cornersFromUserInteraction: List<PointF>,
): DocumentStraighteningResult? {
    // @Tag("Straightening an image with prior known corners")
    val straighteningParameters = DocumentStraighteningParameters(
        straighteningMode = DocumentStraighteningMode.STRAIGHTEN
    ).apply {
        /** How to handle documents that are partially out of the frame: inpaint the missing parts or fail. */
        partiallyVisibleDocumentsHandlingMode = PartiallyVisibleDocumentsHandlingMode.INPAINTING

        /** Additionally return a mask of the pixels that were inpainted. */
        returnInpaintedRegionsMask = true

        /**
         * If the detected contour deviates from the prior corners by this fraction of the shortest image side or more,
         * the document is cropped by the prior corners and then straightened.
         */
        straighteningMaxCornerError = 0.03
    }

    /**
     * The corners must be normalized to [0, 1] and ordered clockwise starting from the top left:
     * top-left, top-right, bottom-right, bottom-left.
     * Use this method only when the corners come from a user interaction. In all other cases prefer `straightenImage`.
     */
    return ScanbotSDK.documentEnhancer.straightenImageWithPriorCorners(
        image = imageRef,
        straighteningParameters = straighteningParameters,
        priorCornersNormalized = cornersFromUserInteraction,
    ).fold(onSuccess = { result ->
        println("Status: ${result.status}, inpainted fraction: ${result.inpaintedPixelsFraction}")
        result
    }, onFailure = { error ->
        println("Failed to straighten image: ${error.message ?: "Unknown error"}")
        null
    })
    // @EndTag("Straightening an image with prior known corners")
}
