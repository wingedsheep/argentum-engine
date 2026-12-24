package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SlimefootAndSquee = card("Slimefoot and Squee") {
    manaCost = "{B}{R}{G}"
    colorIdentity = "BRG"
    typeLine = "Legendary Creature — Fungus Goblin"
    power = 3
    toughness = 3
    oracleText = "Whenever Slimefoot and Squee enters or attacks, create a 1/1 green Saproling creature token.\n" +
        "{1}{B}{R}{G}, Sacrifice a Saproling: Return this card and up to one other target creature card " +
        "from your graveyard to the battlefield. Activate only as a sorcery."

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 1,
            creatureTypes = setOf("Saproling"),
            colors = setOf(Color.GREEN),
            imageUri = "https://cards.scryfall.io/normal/front/1/e/1e584eb2-fa22-4d75-b612-e25ecf827918.jpg?1783931099"
        )
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{B}{R}{G}"), Costs.Sacrifice(GameObjectFilter.Permanent.withSubtype("Saproling")))
        target(TargetFilter.CreatureInYourGraveyard.other(), optional = true)
        // One move, so each sees the other enter.
        effect = Effects.Pipeline {
            val self = filter(gather(CardSource.Entity(EffectTarget.Self)), GameObjectFilter.Any.currentlyIn(Zone.GRAVEYARD))
            val both = shufflePile(listOf(self, gather(CardSource.ChosenTargets)))
            move(both, CardDestination.ToZone(Zone.BATTLEFIELD))
        }
        activateFromZone = Zone.GRAVEYARD
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "447"
        artist = "Victor Adame Minguez"
        imageUri = "https://cards.scryfall.io/normal/front/9/e/9e449e38-6f03-4316-8ebc-d0faf79d6bc7.jpg?1783917078"
        ruling("2023-04-14", "You don't have to choose a target to activate the last ability. However, if you do, and that target is illegal at the time the ability tries to resolve, it won't resolve and none of its effects will happen. Slimefoot and Squee won't be returned to the battlefield.")
    }
}
