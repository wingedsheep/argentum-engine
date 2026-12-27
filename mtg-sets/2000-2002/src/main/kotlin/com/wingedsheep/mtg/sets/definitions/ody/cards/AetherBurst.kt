package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AetherBurst = card("Aether Burst") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Return up to X target creatures to their owners' hands, where X is one plus the number of cards " +
        "named Aether Burst in all graveyards as you cast this spell."

    spell {
        // The spell is already on the stack as targets are chosen, so one cast from a graveyard doesn't count itself.
        val copies = DynamicAmounts.count(
            Player.Each, Zone.GRAVEYARD, GameObjectFilter.Any.named("Aether Burst").notSourceItself()
        )
        targets(TargetFilter.Creature, optional = true, dynamicMaxCount = copies + 1)
        effect = Effects.ForEachTarget(Effects.Move(EffectTarget.ContextTarget(0), Zone.HAND))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "60"
        artist = "Adam Rex"
        flavorText = "As fleeting as a cephalid's promise."
        imageUri = "https://cards.scryfall.io/normal/front/3/d/3d09ea4a-0d3a-40b8-be0f-a31693099c4f.jpg?1783945267"
    }
}
