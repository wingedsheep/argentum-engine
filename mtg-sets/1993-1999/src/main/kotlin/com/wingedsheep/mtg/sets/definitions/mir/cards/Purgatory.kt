package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Purgatory = card("Purgatory") {
    manaCost = "{2}{W}{B}"
    colorIdentity = "WB"
    typeLine = "Enchantment"
    oracleText = "Whenever a nontoken creature is put into your graveyard from the battlefield, exile that card.\n" +
        "At the beginning of your upkeep, you may pay {4} and 2 life. If you do, return a card exiled with " +
        "this enchantment to the battlefield."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.ownedByYou().nontoken()).dies()
        effect = Effects.Pipeline {
            val card = gather(CardSource.Entity(EffectTarget.TriggeringEntity))
            exile(filter(card, GameObjectFilter.Any.currentlyIn(Zone.GRAVEYARD)), linkToSource = true)
        }
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.MayPay(
            cost = Effects.PayMana("{4}") then Effects.PayLife(2),
            then = Effects.Pipeline {
                val cards = gather(CardSource.FromLinkedExile())
                val chosen = chooseExactly(1, cards, prompt = "Choose a card to return to the battlefield")
                move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD), unlinkFromSource = true)
            }
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "275"
        artist = "Mike Dringenberg"
        imageUri = "https://cards.scryfall.io/normal/front/9/e/9ed5e58b-46f3-437c-89ac-24235a65bd1f.jpg?1783947051"
        ruling("2008-08-01", "If this card changes controllers between putting the upkeep triggered ability on the stack and resolving it, the creature is put onto the battlefield under the control of the player who controlled this card when the ability was put on the stack.")
        ruling("2008-04-01", "This has been restored to a triggered ability that triggers when a nontoken creature is put into a graveyard from the battlefield, rather than a replacement effect. The creature does go to the graveyard, and will trigger any other abilities that look for this event.")
        ruling("2004-10-04", "If an opponent takes control of this card and pays for the upkeep ability, the creatures will enter under their control even if you exiled them.")
        ruling("2004-10-04", "If destroyed at the same time some creatures are destroyed, the destroyed creatures are exiled and stay exiled.")
    }
}
