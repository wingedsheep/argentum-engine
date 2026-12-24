package com.wingedsheep.mtg.sets.definitions.afc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DeathTyrant = card("Death Tyrant") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Beholder Skeleton"
    power = 4
    toughness = 6
    oracleText = "Menace\n" +
        "Negative Energy Cone — Whenever an attacking creature you control or a blocking creature an " +
        "opponent controls dies, create a 2/2 black Zombie creature token.\n" +
        "{5}{B}: Return this card from your graveyard to the battlefield tapped."

    keywords(Keyword.MENACE)

    triggeredAbility {
        trigger = Triggers.or(
            Triggers.a(GameObjectFilter.Creature.attacking().youControl()).dies(),
            Triggers.a(GameObjectFilter.Creature.blocking().opponentControls()).dies()
        )
        effect = Effects.CreateToken(power = 2, toughness = 2, colors = setOf(Color.BLACK), creatureTypes = setOf("Zombie"), imageUri = "https://cards.scryfall.io/normal/front/3/d/3d13fb9e-6906-47d3-b22d-c8817b2403b3.jpg?1783925228")
    }

    activatedAbility {
        cost = Costs.Mana("{5}{B}")
        effect = Effects.PutOntoBattlefieldFromGraveyard(EffectTarget.Self, tapped = true)
        activateFromZone = Zone.GRAVEYARD
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "23"
        artist = "Nicholas Gregory"
        imageUri = "https://cards.scryfall.io/normal/front/b/9/b9e508e9-c190-4db2-a278-9dbb09515ae2.jpg?1783926251"
    }
}
