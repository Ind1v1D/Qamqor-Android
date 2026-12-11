package com.example.qamqorapp.presentation.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.qamqorapp.R
import com.example.qamqorapp.data.local.AndroidPhotoDecoder
import com.example.qamqorapp.data.local.Seed
import com.example.qamqorapp.domain.model.PostStatus
import com.example.qamqorapp.domain.model.Species
import com.example.qamqorapp.presentation.theme.LocalQamqorColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

private val postPhotoDecoder = AndroidPhotoDecoder(targetPx = 960)

@DrawableRes
fun resolveBundledPhotoRes(photoUri: String): Int? = when (photoUri) {
    Seed.PHOTO_REX -> R.drawable.pet_rex_shepherd
    Seed.PHOTO_GINGER_CAT -> R.drawable.pet_ginger_cat
    Seed.PHOTO_MURKA -> R.drawable.pet_murka_tabby
    Seed.PHOTO_JACK -> R.drawable.pet_jack_terrier
    Seed.PHOTO_BARSIK -> R.drawable.pet_barsik_husky
    Seed.PHOTO_LAIKA -> R.drawable.pet_laika_found
    Seed.PHOTO_PARROT -> R.drawable.pet_african_grey
    else -> null
}

@DrawableRes
fun speciesIconRes(species: Species): Int = when (species) {
    Species.DOG -> R.drawable.ic_pet_dog
    Species.CAT -> R.drawable.ic_pet_cat
    Species.OTHER -> R.drawable.ic_stat_paw
}

@Composable
fun speciesSingularLabel(species: Species): String = stringResource(
    when (species) {
        Species.DOG -> R.string.species_dog
        Species.CAT -> R.string.species_cat
        Species.OTHER -> R.string.species_other
    },
)

@Composable
fun PostPhoto(
    photoUri: String,
    species: Species,
    status: PostStatus,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    placeholderIconSize: Dp = 44.dp,
) {
    val bundledRes = resolveBundledPhotoRes(photoUri)
    if (bundledRes != null) {
        Image(
            painter = painterResource(id = bundledRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier,
        )
        return
    }

    val decodedBitmap: ImageBitmap? by produceState<ImageBitmap?>(initialValue = null, key1 = photoUri) {
        value = if (photoUri.isNotBlank()) {
            withContext(Dispatchers.IO) {
                val file = File(photoUri)
                if (file.isFile) runCatching { postPhotoDecoder.decode(file) }.getOrNull() else null
            }
        } else {
            null
        }
    }

    val bitmap = decodedBitmap
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier,
        )
    } else {
        PostPhotoPlaceholder(
            species = species,
            status = status,
            iconSize = placeholderIconSize,
            modifier = modifier,
        )
    }
}

@Composable
private fun PostPhotoPlaceholder(
    species: Species,
    status: PostStatus,
    iconSize: Dp,
    modifier: Modifier = Modifier,
) {
    val colors = LocalQamqorColors.current
    val tint = when (status) {
        PostStatus.LOST -> colors.lostInk
        PostStatus.FOUND -> colors.foundInk
        PostStatus.ADOPT -> colors.adoptInk
    }
    val startBg = when (status) {
        PostStatus.LOST -> colors.dangerSoft
        PostStatus.FOUND -> colors.blueSoft
        PostStatus.ADOPT -> colors.amberSoft
    }

    Box(
        modifier = modifier.background(
            Brush.linearGradient(
                listOf(startBg, colors.bg),
            ),
        ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(id = speciesIconRes(species)),
            contentDescription = null,
            tint = tint.copy(alpha = 0.7f),
            modifier = Modifier.size(iconSize),
        )
    }
}
