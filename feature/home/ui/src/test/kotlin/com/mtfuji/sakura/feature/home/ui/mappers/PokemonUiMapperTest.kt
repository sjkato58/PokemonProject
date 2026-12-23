package com.mtfuji.sakura.feature.home.ui.mappers

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.mtfuji.sakura.domain.pokemon.models.PokemonModel
import com.mtfuji.sakura.feature.home.ui.models.PokemonUi
import org.junit.jupiter.api.Test

class PokemonUiMapperTest {
    @Test
    fun `given a hyphenated name when mapped then name and number are formatted for display`() {
        val model = PokemonModel(id = 122, name = "mr-mime", imageUrl = "url")

        assertThat(model.toPokemonUi())
            .isEqualTo(PokemonUi(id = 122, name = "Mr Mime", number = "#0122", imageUrl = "url"))
    }
}
