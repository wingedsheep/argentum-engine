package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val RayneAcademyChancellor = card("Rayne, Academy Chancellor") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Wizard"
    power = 1
    toughness = 1
    oracleText = "Whenever you or a permanent you control becomes the target of a spell or ability an opponent " +
        "controls, you may draw a card. You may draw an additional card if Rayne is enchanted."

    triggeredAbility {
        trigger = Triggers.or(
            Triggers.you.becomesTarget(byOpponent = true),
            Triggers.a(GameObjectFilter.Permanent.youControl()).becomesTarget(byOpponent = true)
        )
        effect = Effects.May(Effects.DrawCards(1)) then Effects.If(
            Conditions.SourceMatches(GameObjectFilter.Permanent.enchanted()),
            then = Effects.May(Effects.DrawCards(1))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "43"
        artist = "Matthew D. Wilson"
        imageUri = "https://cards.scryfall.io/normal/front/8/e/8ee6480c-7697-47e2-893b-ca88c0ab3376.jpg?1783946077"
        ruling("2005-08-01", "When casting an Aura on this card, the triggered ability will resolve before the Aura enters.")
        ruling("2004-10-04", "If a spell or ability targets multiple permanents you control or targets you and one or more of your permanents, this triggers once for each such target.")
        ruling("2004-10-04", "The \"if\" in the card text does not have a special meaning. You check if this card is enchanted when the ability resolves and draw 1 or 2 cards.")
    }
}
