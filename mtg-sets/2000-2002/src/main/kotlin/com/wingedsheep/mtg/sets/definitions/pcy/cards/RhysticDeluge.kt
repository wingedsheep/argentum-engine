package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RhysticDeluge = card("Rhystic Deluge") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "{U}: Tap target creature unless its controller pays {1}."

    activatedAbility {
        cost = Costs.Mana("{U}")
        val t = target(TargetFilter.Creature)
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.Mana("{1}"),
            suffer = Effects.Tap(t),
            player = EffectTarget.PlayerRef(Player.ControllerOf("target creature", t))
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "43"
        artist = "Pete Venters"
        flavorText = "\"I'll rain down on you with the power of magic itself. Then we'll see who prevails.\"\n—Alexi, zephyr mage"
        imageUri = "https://cards.scryfall.io/normal/front/0/a/0a3dd540-7f54-46fe-b1e8-7b07f57e71d0.jpg?1783945790"
        ruling("2004-10-04", "The creature’s controller gets the option to pay when this ability resolves.")
    }
}
