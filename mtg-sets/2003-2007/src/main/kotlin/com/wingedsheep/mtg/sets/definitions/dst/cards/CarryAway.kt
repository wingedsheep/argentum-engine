package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ControlEnchantedPermanent
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val CarryAway = card("Carry Away") {
    manaCost = "{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant Equipment\n" +
        "When this Aura enters, unattach enchanted Equipment.\n" +
        "You control enchanted Equipment."

    auraTarget = TargetObject(filter = TargetFilter(GameObjectFilter.Artifact.withSubtype("Equipment")))

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.UnattachEquipment(EffectTarget.EnchantedPermanent)
    }

    staticAbility {
        ability = ControlEnchantedPermanent
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "19"
        artist = "Jim Nelson"
        flavorText = "Stealing goblin weapons would be easier if the goblins were smart enough to let go."
        imageUri = "https://cards.scryfall.io/normal/front/9/a/9a17e86f-410e-42d0-8ef8-739ea26da0a7.jpg?1783944450"
        ruling("2004-12-01", "Normally, gaining control of an Equipment doesn't change what it's attached to. However, Carry Away has a triggered ability that unattaches the Equipment from whatever it's attached to. The Equipment's new controller can activate its equip ability to move it onto a creature they control.")
    }
}
