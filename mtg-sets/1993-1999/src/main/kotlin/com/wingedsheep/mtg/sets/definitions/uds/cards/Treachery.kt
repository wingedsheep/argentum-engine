package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ControlEnchantedPermanent
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val Treachery = card("Treachery") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "When this Aura enters, untap up to five lands.\n" +
        "You control enchanted creature."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val lands = gather(CardSource.BattlefieldMatching(filter = GameObjectFilter.Land))
            val chosen = chooseUpTo(5, from = lands, prompt = "Choose up to five lands to untap")
            run(Effects.TapCollection(collection = chosen, tap = false))
        }
    }

    staticAbility {
        ability = ControlEnchantedPermanent
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "50"
        artist = "Matthew D. Wilson"
        flavorText = "\"The academy educates; I employ. It's a perfect arrangement.\"\n—Gatha, Tolarian renegade"
        imageUri = "https://cards.scryfall.io/normal/front/6/1/613694aa-b169-400d-8063-2b83d8303611.jpg?1783946075"
        ruling("2022-12-08", "You choose which lands to untap as the triggered ability resolves. They aren't targeted, and they don't have to be lands that you control.")
        ruling("2004-10-04", "You can untap 0 to 5 lands.")
    }
}
