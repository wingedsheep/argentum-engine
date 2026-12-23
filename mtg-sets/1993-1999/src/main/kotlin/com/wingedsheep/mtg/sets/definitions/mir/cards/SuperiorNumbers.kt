package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SuperiorNumbers = card("Superior Numbers") {
    manaCost = "{G}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Superior Numbers deals damage to target creature equal to the number of creatures you control in " +
        "excess of the number of creatures target opponent controls."

    spell {
        val creature = target(TargetFilter.Creature)
        val opponent = target(Targets.Opponent)
        val theirs = DynamicAmounts.battlefield(opponent.asPlayer, GameObjectFilter.Creature).count()
        effect = Effects.DealDamage(
            DynamicAmounts.nonNegative(DynamicAmounts.creaturesYouControl() - theirs),
            creature
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "244"
        artist = "Geofrey Darrow"
        imageUri = "https://cards.scryfall.io/normal/front/4/3/43d90914-ddfc-49c2-8e58-fdc3693040f2.jpg?1783947058"
        ruling("2008-08-01", "As you cast this, you target a creature and an opponent. The opponent does not have to be that creature’s controller.")
        ruling("2008-08-01", "If the creature becomes an illegal target before the spell resolves (but the opponent doesn’t), the spell will be unable to affect that creature. Although the spell will still resolve, it won’t deal any damage.")
    }
}
