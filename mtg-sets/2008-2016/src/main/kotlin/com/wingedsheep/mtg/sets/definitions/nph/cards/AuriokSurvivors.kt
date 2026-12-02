package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Auriok Survivors
 * {5}{W}
 * Creature — Human Soldier
 * 4/6
 *
 * When this creature enters, you may return target Equipment card from your graveyard to the
 * battlefield. If you do, you may attach it to this creature.
 *
 * - The returned card keeps its entity id across the graveyard → battlefield move, so the attach
 *   reads the same target slot.
 * - If Auriok Survivors has left the battlefield by resolution, the Equipment still returns and
 *   stays unattached (ruling) — the attach is a no-op when the host isn't on the battlefield.
 */
val AuriokSurvivors = card("Auriok Survivors") {
    manaCost = "{5}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    power = 4
    toughness = 6
    oracleText = "When this creature enters, you may return target Equipment card from your graveyard " +
        "to the battlefield. If you do, you may attach it to this creature."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val equipment = target(
            TargetFilter(
                baseFilter = GameObjectFilter.Artifact.withSubtype(Subtype.EQUIPMENT).ownedByYou(),
                zone = Zone.GRAVEYARD
            ),
        )
        // "If you do" = the controller chose to return it: the target is the ability's only
        // target, so an illegal target fizzles the whole ability and the return can't fail.
        effect = Effects.May(
            Effects.PutOntoBattlefieldFromGraveyard(equipment) then Effects.May(
                Effects.AttachTargetEquipmentToCreature(
                    equipmentTarget = equipment,
                    creatureTarget = EffectTarget.Self
                ),
                prompt = "Attach the returned Equipment to Auriok Survivors?"
            ),
            prompt = "Return the target Equipment card from your graveyard to the battlefield?"
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "3"
        artist = "James Ryman"
        flavorText = "\"We are Mirrodin's children. We will reclaim her—one scrap at a time, if we have to.\""
        imageUri = "https://cards.scryfall.io/normal/front/d/e/deffb601-6a53-4d88-a6af-686ce97eb4f0.jpg?1783941328"
        ruling("2011-06-01", "If Auriok Survivors is no longer on the battlefield when its \"enters\" ability resolves, the Equipment will return to the battlefield and remain unattached.")
    }
}
