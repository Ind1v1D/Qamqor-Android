package com.example.qamqorapp.presentation.components

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.qamqorapp.R
import com.example.qamqorapp.domain.model.District
import com.example.qamqorapp.domain.model.PostStatus
import com.example.qamqorapp.domain.model.Species

@StringRes
fun District.labelRes(): Int = when (this) {
    District.ALMALINSKY -> R.string.district_almalinsky
    District.MEDEUSKY -> R.string.district_medeusky
    District.BOSTANDYK -> R.string.district_bostandyk
    District.NAURYZBAY -> R.string.district_nauryzbay
    District.TURKSIB -> R.string.district_turksib
    District.ALATAU -> R.string.district_alatau
    District.YESSIL -> R.string.district_yessil
    District.ZARECHNY -> R.string.district_zarechny
}

@Composable
fun statusLabel(status: PostStatus): String = stringResource(
    when (status) {
        PostStatus.LOST -> R.string.status_lost
        PostStatus.FOUND -> R.string.status_found
        PostStatus.ADOPT -> R.string.status_adopt
    },
)

@Composable
fun speciesLabel(species: Species): String = stringResource(
    when (species) {
        Species.DOG -> R.string.chip_dogs
        Species.CAT -> R.string.chip_cats
        Species.OTHER -> R.string.chip_other
    },
)
