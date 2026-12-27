package com.wingedsheep.mtg.sets.definitions.acr.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HemlockVial = card("Hemlock Vial") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Artifact"
    oracleText = "When this artifact enters, you draw a card and you lose 1 life.\n" +
        "{B}, {T}, Sacrifice this artifact: Each equipped creature and Equipment you control gains deathtouch until end of turn."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.DrawCards(1) then Effects.LoseLife(1, EffectTarget.Controller)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{B}"), Costs.Tap, Costs.SacrificeSelf)
        effect = Effects.ForEachInGroup(
            GroupFilter(
            GameObjectFilter.Creature.equipped().youControl() or
                GameObjectFilter.Permanent.withSubtype(Subtype.EQUIPMENT).youControl()
        ),
            Effects.GrantKeyword(Keyword.DEATHTOUCH, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "26"
        artist = "Daniel Correia"
        flavorText = "Just what the doctor ordered."
        imageUri = "https://cards.scryfall.io/normal/front/7/e/7ea6cde3-a4e6-4052-aca3-4d209be15db3.jpg?1783910980"
        ruling("2024-07-05", "The set of creatures that gain deathtouch is determined as Hemlock Vial’s last ability resolves. Creatures you control that become equipped later in the turn won’t gain deathtouch, even if the Equipment that becomes attached to them has deathtouch.")
    }
}
