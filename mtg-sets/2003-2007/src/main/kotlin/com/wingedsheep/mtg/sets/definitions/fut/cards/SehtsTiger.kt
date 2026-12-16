package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Seht's Tiger
 * {2}{W}{W}
 * Creature — Cat
 * 3/3
 * Flash
 * When this creature enters, you gain protection from the color of your choice until end of turn.
 *
 * The color is chosen as the trigger resolves; aimed at the controller, the chosen-color grant
 * becomes player protection from that color (Faith's Shield's player half).
 */
val SehtsTiger = card("Seht's Tiger") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Cat"
    power = 3
    toughness = 3
    oracleText = "Flash (You may cast this spell any time you could cast an instant.)\n" +
        "When this creature enters, you gain protection from the color of your choice until end of turn. " +
        "(You can't be targeted, dealt damage, or enchanted by anything of the chosen color.)"

    keywords(Keyword.FLASH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ChooseColorThen(Effects.GrantProtectionFromChosenColor(EffectTarget.Controller))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "31"
        artist = "Thomas Gianni"
        imageUri = "https://cards.scryfall.io/normal/front/2/0/2092edca-cdc9-47e2-9c0c-e73c5a657777.jpg?1783943123"
    }
}
