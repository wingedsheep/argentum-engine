package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Rebuff the Wicked
 * {W}
 * Instant
 * Counter target spell that targets a permanent you control.
 *
 * One matching permanent among several targets is enough, and it has to still be on the battlefield
 * under your control; whether it is still a legal target for that spell doesn't matter.
 */
val RebuffTheWicked = card("Rebuff the Wicked") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Counter target spell that targets a permanent you control."

    spell {
        target(TargetFilter.SpellOnStack.targetsMatching(GameObjectFilter.Permanent.youControl()))
        effect = Effects.CounterSpell()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "12"
        artist = "Stephen Tappin"
        flavorText = "\"I cannot teach you their brand of magic, but I can teach you how to defend against it.\"\n—Tavalus, priest of Korlis"
        imageUri = "https://cards.scryfall.io/normal/front/f/a/fa47fcce-d4c4-40a2-8853-6d7569d50926.jpg?1783943169"
        ruling("2021-03-19", "Rebuff the Wicked can target a spell that has multiple targets, as long as at least one of those targets is a permanent you control.")
        ruling("2021-03-19", "If the permanent you control targeted by the target spell leaves the battlefield, that spell is no longer a legal target for Rebuff the Wicked. On the other hand, if that targeted permanent becomes an illegal target for the target spell but remains on the battlefield under your control, the target spell is still a legal target for Rebuff the Wicked.")
    }
}
