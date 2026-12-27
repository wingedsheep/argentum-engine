package com.wingedsheep.sdk.dsl

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.effects.TokenTemplateSource
import com.wingedsheep.sdk.scripting.util.numberToWord

/** The same trigger can be printed on a permanent or granted to another permanent. */
fun afterlifeAbility(count: Int, imageUri: String? = null, description: String? = null): TriggeredAbility {
    val quantity = if (count == 1) "a" else numberToWord(count)
    val noun = if (count == 1) "token" else "tokens"
    return TriggeredAbility.create(
        trigger = Triggers.self.dies(),
        effect = Effects.CreateToken(
            count = count,
            power = 1,
            toughness = 1,
            colors = setOf(Color.WHITE, Color.BLACK),
            creatureTypes = setOf("Spirit"),
            keywords = setOf(Keyword.FLYING),
            imageUri = imageUri,
            templateSource = TokenTemplateSource.NOT_PRINTED,
        ),
        descriptionOverride = description ?: "Afterlife $count (When this creature dies, create $quantity " +
            "1/1 white and black Spirit creature $noun with flying.)"
    )
}

fun CardBuilder.afterlife(count: Int, imageUri: String? = null, description: String? = null) {
    triggeredAbilities.add(afterlifeAbility(count, imageUri, description))
}
