package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DecayingSoil = card("Decaying Soil") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, exile a card from your graveyard.\n" +
        "Threshold — As long as there are seven or more cards in your graveyard, this enchantment has " +
        "\"Whenever a nontoken creature is put into your graveyard from the battlefield, you may pay {1}. " +
        "If you do, return that card to your hand.\""

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.Pipeline {
            exile(chooseExactly(1, gather(Zone.GRAVEYARD, Player.You)))
        }
    }

    staticAbility {
        condition = Conditions.CardsInGraveyardAtLeast(7)
        ability = GrantTriggeredAbility(
            ability = grantedTriggeredAbility {
                trigger = Triggers.a(GameObjectFilter.Creature.ownedByYou().nontoken()).dies()
                effect = Effects.MayPay(ManaCost.parse("{1}"), Effects.ReturnToHand(EffectTarget.TriggeringEntity))
            },
            filter = GroupFilter.source()
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "127"
        artist = "Don Hazeltine"
        imageUri = "https://cards.scryfall.io/normal/front/f/2/f2bea0ec-52e0-4f45-a445-8805dc6ed596.jpg?1783945248"
        ruling("2004-10-04", "Multiple creatures going to the graveyard at the same time all end up there at once, so either all of them or none of them will cause the trigger to go off, depending on whether or not Threshold was met prior to the creatures going to the graveyard.")
        ruling("2004-10-04", "The ability in Threshold will trigger only if Threshold was met before the creature goes to the graveyard. So the one that causes Threshold to be met will not trigger the ability.")
    }
}
