package com.wingedsheep.mtg.sets.definitions.dmc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.UntapFilteredDuringOtherUntapSteps
import com.wingedsheep.sdk.scripting.events.Recipient

val OhabiCaleria = card("Ohabi Caleria") {
    manaCost = "{1}{G}{W}"
    colorIdentity = "WG"
    typeLine = "Legendary Creature — Elf Archer"
    power = 1
    toughness = 3
    oracleText = "Reach\n" +
        "Untap all Archers you control during each other player's untap step.\n" +
        "Whenever an Archer you control deals damage to a creature, you may pay {2}. If you do, draw a card."

    keywords(Keyword.REACH)

    staticAbility {
        ability = UntapFilteredDuringOtherUntapSteps(GameObjectFilter.Permanent.withSubtype("Archer"))
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.withSubtype("Archer").youControl()).dealsDamage(Recipient.AnyCreature)
        effect = Effects.MayPay(ManaCost.parse("{2}"), Effects.DrawCards(1))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "36"
        artist = "Néstor Ossandón Leal"
        imageUri = "https://cards.scryfall.io/normal/front/8/2/82003d72-5138-4341-a53a-62b794f2bce1.jpg?1783921462"
        ruling("2022-09-09", "Effects that say an Archer you control “doesn’t untap during your untap step” or “doesn’t untap during its controller’s untap step” won’t prevent Ohabi Caleria from causing you to untap it during other players’ untap steps.")
        ruling("2022-09-09", "All your Archers untap during each other player’s untap step. You have no choice about what untaps.")
    }
}
