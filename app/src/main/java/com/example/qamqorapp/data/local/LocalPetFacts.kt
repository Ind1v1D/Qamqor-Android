package com.example.qamqorapp.data.local

import com.example.qamqorapp.domain.model.PetFact
import com.example.qamqorapp.domain.model.PetFactCategory

object LocalPetFacts {
    val russian: List<PetFact> = listOf(
        PetFact(
            id = 1L,
            text = "В отличие от собак, кошки не чувствуют сладкий вкус — за это отвечает мутация в одном из вкусовых рецепторов.",
            category = PetFactCategory.CAT,
        ),
        PetFact(
            id = 2L,
            text = "Когда кошка охотится, она держит голову ровно, а собаки и люди при движении покачивают головой.",
            category = PetFactCategory.CAT,
        ),
        PetFact(
            id = 3L,
            text = "Научное название кошачьего волосяного комка — безоар.",
            category = PetFactCategory.CAT,
        ),
        PetFact(
            id = 4L,
            text = "Группу кошек называют «клаудер» — от английского слова clowder.",
            category = PetFactCategory.CAT,
        ),
        PetFact(
            id = 5L,
            text = "Кошка не может спуститься с дерева головой вперёд: когти на её лапах загнуты в одну сторону, поэтому спускаться приходится задом наперёд.",
            category = PetFactCategory.CAT,
        ),
        PetFact(
            id = 6L,
            text = "Отпечаток носа каждой собаки так же уникален, как отпечаток пальца человека.",
            category = PetFactCategory.DOG,
        ),
        PetFact(
            id = 7L,
            text = "Учёные оценивают численность собак в мире примерно в 400–900 миллионов.",
            category = PetFactCategory.DOG,
        ),
        PetFact(
            id = 8L,
            text = "Собаки спят в среднем 10 часов в сутки, а щенки — до 18 часов.",
            category = PetFactCategory.DOG,
        ),
        PetFact(
            id = 9L,
            text = "Многие проблемы с лапами у собак возникают из-за слишком длинных когтей — их важно регулярно подстригать.",
            category = PetFactCategory.DOG,
        ),
        PetFact(
            id = 10L,
            text = "Сердце собаки может биться до 120 ударов в минуту — примерно на 50% быстрее, чем сердце человека.",
            category = PetFactCategory.DOG,
        ),
    )
}
