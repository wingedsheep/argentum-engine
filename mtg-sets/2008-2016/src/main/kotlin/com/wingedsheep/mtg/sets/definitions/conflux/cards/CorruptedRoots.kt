package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Corrupted Roots
 * {B}
 * Enchantment — Aura
 * Enchant Forest or Plains
 * Whenever enchanted land becomes tapped, its controller loses 2 life.
 *
 * Contaminated Ground's cause-agnostic attached tap trigger on a Forest-or-Plains aura filter; the
 * trigger binds the enchanted land as the triggering entity, so "its controller" is
 * [EffectTarget.ControllerOfTriggeringEntity].
 */
val CorruptedRoots = card("Corrupted Roots") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant Forest or Plains\nWhenever enchanted land becomes tapped, its controller loses 2 life."
    auraTarget = TargetObject(filter = TargetFilter(GameObjectFilter.Land.withAnySubtype("Forest", "Plains")))

    triggeredAbility {
        trigger = Triggers.attached.becomesTapped()
        effect = Effects.LoseLife(2, EffectTarget.ControllerOfTriggeringEntity)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "41"
        artist = "Mark Hyzer"
        flavorText = "The bones of Jund's dead resurfaced in Naya, poisoning the jungle and killing the sunseeders' crops."
        imageUri = "https://cards.scryfall.io/normal/front/c/8/c8a7fe66-db40-4eca-8953-0eb2cf98e4e8.jpg?1783942484"
        ruling(
            "2009-02-01",
            "Corrupted Roots can enchant only a Forest or a Plains. It checks the enchanted land's subtypes, not its name. If at any time the enchanted land is neither a Forest nor a Plains (due to Unstable Frontier's ability, perhaps), Corrupted Roots is put into its owner's graveyard as a state-based action.",
        )
        ruling(
            "2009-02-01",
            "Corrupted Roots doesn't care why the enchanted land becomes tapped. If that land changes from being untapped to being tapped for any reason, the ability will trigger.",
        )
    }
}
