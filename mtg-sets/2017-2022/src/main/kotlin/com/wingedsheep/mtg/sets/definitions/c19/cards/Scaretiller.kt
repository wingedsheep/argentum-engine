package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Scaretiller = card("Scaretiller") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Scarecrow"
    power = 1
    toughness = 4
    oracleText = "Whenever this creature becomes tapped, choose one —\n" +
        "• You may put a land card from your hand onto the battlefield tapped.\n" +
        "• Return target land card from your graveyard to the battlefield tapped."

    triggeredAbility {
        trigger = Triggers.self.becomesTapped()
        effect = ModalEffect.chooseOne(
            Mode.noTarget(
                Patterns.Hand.putFromHand(GameObjectFilter.Land, entersTapped = true),
                "You may put a land card from your hand onto the battlefield tapped",
            ),
            mode("Return target land card from your graveyard to the battlefield tapped") {
                val land = target(TargetFilter(GameObjectFilter.Land.ownedByYou(), zone = Zone.GRAVEYARD))
                effect = Effects.Move(land, Zone.BATTLEFIELD, ZonePlacement.Tapped)
            },
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "57"
        artist = "Jakub Kasper"
        flavorText = "Fields of battle turn to fields of grain."
        imageUri = "https://cards.scryfall.io/normal/front/7/7/7729fb41-3025-4e7b-8cf3-003fdc10300b.jpg?1783932792"
        ruling("2019-08-23", "Scaretiller's ability is a triggered ability, not an activated ability. It doesn't allow you to tap it whenever you want; rather, you need some other way of tapping it, such as by attacking.")
        ruling("2019-08-23", "If Scaretiller becomes tapped while casting a spell or activating an ability, that spell or ability resolves after Scaretiller's triggered ability has resolved.")
        ruling("2019-08-23", "Neither mode of Scaretiller's ability counts as playing a land. It can put a land card onto the battlefield even if you've already played your land for the turn, and even if it's not your turn.")
    }
}
