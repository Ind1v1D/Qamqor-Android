package com.example.qamqorapp.data.local

import android.content.Context
import androidx.annotation.StringRes
import com.example.qamqorapp.R
import com.example.qamqorapp.data.local.entity.PostEntity
import com.example.qamqorapp.domain.model.District
import com.example.qamqorapp.domain.model.PostStatus
import com.example.qamqorapp.domain.model.Species
import java.util.Calendar

object Seed {
    private const val MINUTE = 60_000L
    private const val HOUR = 60 * MINUTE

    const val PHOTO_REX = "res:pet_rex_shepherd"
    const val PHOTO_GINGER_CAT = "res:pet_ginger_cat"
    const val PHOTO_MURKA = "res:pet_murka_tabby"
    const val PHOTO_JACK = "res:pet_jack_terrier"
    const val PHOTO_BARSIK = "res:pet_barsik_husky"
    const val PHOTO_LAIKA = "res:pet_laika_found"
    const val PHOTO_PARROT = "res:pet_african_grey"

    private fun atLocalTime(now: Long, daysAgo: Int, hour: Int, minute: Int): Long =
        Calendar.getInstance().apply {
            timeInMillis = now
            add(Calendar.DAY_OF_YEAR, -daysAgo)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

    private fun Context.text(@StringRes id: Int): String = getString(id)

    fun posts(context: Context, now: Long = System.currentTimeMillis()): List<PostEntity> = listOf(
        PostEntity(
            status = PostStatus.LOST,
            species = Species.DOG,
            name = context.text(R.string.seed_p1_name),
            breed = context.text(R.string.seed_p1_breed),
            district = District.ALMALINSKY,
            address = context.text(R.string.seed_p1_address),
            marks = context.text(R.string.seed_p1_marks),
            description = context.text(R.string.seed_p1_description),
            emoji = "",
            photoUri = PHOTO_REX,
            phone = "+7 707 000 00 00",
            author = context.text(R.string.seed_author_me),
            createdAt = atLocalTime(now, daysAgo = 1, hour = 19, minute = 5),
            lastSeenAt = atLocalTime(now, daysAgo = 1, hour = 18, minute = 40),
            isFavorite = true,
            isMine = false,
            isSeed = true,
        ),
        PostEntity(
            status = PostStatus.FOUND,
            species = Species.CAT,
            name = context.text(R.string.seed_p2_name),
            breed = context.text(R.string.seed_p2_breed),
            district = District.MEDEUSKY,
            address = context.text(R.string.seed_p2_address),
            marks = context.text(R.string.seed_p2_marks),
            description = context.text(R.string.seed_p2_description),
            emoji = "",
            photoUri = PHOTO_GINGER_CAT,
            phone = "+7 700 111 22 33",
            author = context.text(R.string.seed_author_dauren),
            createdAt = atLocalTime(now, daysAgo = 2, hour = 11, minute = 20),
            lastSeenAt = atLocalTime(now, daysAgo = 2, hour = 11, minute = 20),
            isFavorite = true,
            isSeed = true,
        ),
        PostEntity(
            status = PostStatus.ADOPT,
            species = Species.CAT,
            name = context.text(R.string.seed_p3_name),
            breed = context.text(R.string.seed_p3_breed),
            district = District.BOSTANDYK,
            address = context.text(R.string.seed_p3_address),
            marks = context.text(R.string.seed_p3_marks),
            description = context.text(R.string.seed_p3_description),
            emoji = "",
            photoUri = PHOTO_MURKA,
            phone = "+7 707 000 00 00",
            author = context.text(R.string.seed_author_me),
            createdAt = atLocalTime(now, daysAgo = 5, hour = 10, minute = 0),
            isFavorite = true,
            isSeed = true,
        ),
        PostEntity(
            status = PostStatus.LOST,
            species = Species.DOG,
            name = context.text(R.string.seed_p4_name),
            breed = context.text(R.string.seed_p4_breed),
            district = District.NAURYZBAY,
            address = context.text(R.string.seed_p4_address),
            marks = context.text(R.string.seed_p4_marks),
            description = context.text(R.string.seed_p4_description),
            emoji = "",
            photoUri = PHOTO_JACK,
            phone = "+7 705 444 55 66",
            author = context.text(R.string.seed_author_me),
            createdAt = now - 3 * HOUR,
            lastSeenAt = now - 3 * HOUR,
            isSeed = true,
        ),
        PostEntity(
            status = PostStatus.ADOPT,
            species = Species.DOG,
            name = context.text(R.string.seed_p5_name),
            breed = context.text(R.string.seed_p5_breed),
            district = District.ALATAU,
            address = context.text(R.string.seed_p5_address),
            marks = context.text(R.string.seed_p5_marks),
            description = context.text(R.string.seed_p5_description),
            emoji = "",
            photoUri = PHOTO_BARSIK,
            phone = "+7 700 111 22 33",
            author = context.text(R.string.seed_author_me),
            createdAt = atLocalTime(now, daysAgo = 8, hour = 14, minute = 30),
            isSeed = true,
        ),
        PostEntity(
            status = PostStatus.FOUND,
            species = Species.DOG,
            name = context.text(R.string.seed_p6_name),
            breed = context.text(R.string.seed_p6_breed),
            district = District.ZARECHNY,
            address = context.text(R.string.seed_p6_address),
            marks = context.text(R.string.seed_p6_marks),
            description = context.text(R.string.seed_p6_description),
            emoji = "",
            photoUri = PHOTO_LAIKA,
            phone = "+7 705 444 55 66",
            author = context.text(R.string.seed_author_me),
            createdAt = atLocalTime(now, daysAgo = 7, hour = 16, minute = 10),
            isResolved = true,
            isSeed = true,
        ),
        PostEntity(
            status = PostStatus.FOUND,
            species = Species.OTHER,
            name = context.text(R.string.seed_p7_name),
            breed = context.text(R.string.seed_p7_breed),
            district = District.TURKSIB,
            address = context.text(R.string.seed_p7_address),
            marks = context.text(R.string.seed_p7_marks),
            description = context.text(R.string.seed_p7_description),
            emoji = "",
            photoUri = PHOTO_PARROT,
            phone = "+7 701 222 33 44",
            author = context.text(R.string.seed_author_madina),
            createdAt = now - 26 * HOUR,
            lastSeenAt = now - 26 * HOUR,
            isSeed = true,
        ),
    )
}
