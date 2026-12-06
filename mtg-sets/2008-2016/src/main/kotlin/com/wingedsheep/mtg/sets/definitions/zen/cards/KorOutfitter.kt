package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Kor Outfitter — Zendikar #21
 * {W}{W} · Creature — Kor Soldier · 2/2
 *
 * When this creature enters, you may attach target Equipment you control to target creature you
 * control.
 *
 * The Iron Hills Stalwart shape with both targets required: an ETB trigger choosing an Equipment
 * you control and a creature you control, resolved by [Effects.AttachTargetEquipmentToCreature].
 * "You may" is the trigger's `optional` resolution-time choice.
 */
val KorOutfitter = card("Kor Outfitter") {
    manaCost = "{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Kor Soldier"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, you may attach target Equipment you control to target creature you control."

    triggeredAbility {
        trigger = Triggers.self.enters()
        optional = true
        val equipment = target(TargetFilter(GameObjectFilter.Artifact.withSubtype(Subtype.EQUIPMENT).youControl()))
        val creature = target(TargetFilter(GameObjectFilter.Creature.youControl()))
        effect = Effects.AttachTargetEquipmentToCreature(equipment, creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "21"
        artist = "Kieran Yanner"
        flavorText = "\"We take only what we need to survive. Believe me, you will need this.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/0/00006596-1166-4a79-8443-ca9f82e6db4e.jpg?1783942171"
    }
}
