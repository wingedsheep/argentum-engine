package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Shuriken = card("Shuriken") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature has \"{T}, Unattach Shuriken: Shuriken deals 2 damage to target creature. That creature's controller gains control of Shuriken unless it was unattached from a Ninja.\"\n" +
        "Equip {2} ({2}: Attach to target creature you control. Equip only as a sorcery.)"

    // The host's subtype matters at unattachment, so select the granted ability before paying costs.
    for (ninja in listOf(true, false)) {
        val host = GameObjectFilter.Creature.attachedToBySource()
        staticAbility {
            ability = GrantActivatedAbility(
                ability = grantedActivatedAbility {
                    cost = Costs.Composite(Costs.Tap, Costs.UnattachGrantingPermanent)
                    val creature = target(TargetFilter.Creature)
                    val shuriken = EffectTarget.GrantingSource
                    val damage = Effects.DealDamage(2, creature, damageSource = shuriken)
                    effect = if (ninja) damage else damage then Effects.GiveControl(shuriken, EffectTarget.TargetController)
                },
                filter = GroupFilter(if (ninja) host.withSubtype("Ninja") else host.notSubtype(Subtype("Ninja")))
            )
        }
    }

    equipAbility("{2}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "160"
        artist = "Matt Cavotta"
        imageUri = "https://cards.scryfall.io/normal/front/e/f/ef1e7f3b-55a4-41bf-b7ec-81114f2c63c4.jpg?1783944175"
    }
}
