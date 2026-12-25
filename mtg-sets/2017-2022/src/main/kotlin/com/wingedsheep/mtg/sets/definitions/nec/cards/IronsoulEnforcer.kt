package com.wingedsheep.mtg.sets.definitions.nec.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.AttackPredicate
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val IronsoulEnforcer = card("Ironsoul Enforcer") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Artifact Creature — Human Samurai"
    power = 4
    toughness = 4
    oracleText = "Whenever this creature or a commander you control attacks alone, return target artifact card from " +
        "your graveyard to the battlefield."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Any.sourceItself() or GameObjectFilter.Creature.commander().youControl())
            .attacks(setOf(AttackPredicate.Alone))
        val t = target(TargetFilter.ArtifactInYourGraveyard)
        effect = Effects.Move(t, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "7"
        artist = "Antonio José Manzanedo"
        flavorText = "\"You break it, you buy it. You steal it, I find it.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/2/c2c0dfeb-2af0-4c91-bdfe-5270f64dff03.jpg?1783923999"
    }
}
