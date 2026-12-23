package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val IceCauldron = card("Ice Cauldron") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{X}, {T}: You may exile a nonland card from your hand. You may cast that card for as long as it " +
        "remains exiled. Put a charge counter on this artifact and note the type and amount of mana spent " +
        "to pay this activation cost. Activate only if there are no charge counters on this artifact.\n" +
        "{T}, Remove a charge counter from this artifact: Add this artifact's last noted type and amount " +
        "of mana. Spend this mana only to cast the last card exiled with this artifact."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}"), Costs.Tap)
        restrictions = listOf(
            ActivationRestriction.OnlyIfCondition(Conditions.SourceMatches(GameObjectFilter.Any.withoutCounter(CounterType.CHARGE)))
        )
        effect = Effects.Pipeline {
            val hand = gather(Zone.HAND, filter = GameObjectFilter.Nonland)
            val card = chooseUpTo(1, hand, prompt = "You may exile a nonland card from your hand")
            val exiled = moveTracked(card, CardDestination.ToZone(Zone.EXILE, Player.You), linkToSource = true)
            run(Effects.GrantMayPlayFromExile(exiled, MayPlayExpiry.Permanent, nonLandOnly = true))
            run(Effects.AddCounters(CounterType.CHARGE, 1, EffectTarget.Self))
            run(Effects.NoteManaSpent(exiled))
        }
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.RemoveCounterFromSelf(CounterType.CHARGE))
        effect = Effects.AddNotedMana(onlyToCastLinkedCard = true)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "321"
        artist = "Dan Frazier"
        imageUri = "https://cards.scryfall.io/normal/front/1/a/1a3e095a-7056-4df3-bf7d-9c217d591446.jpg?1783947459"
        ruling("2004-10-04", "The Cauldron counts only mana spent on it. It doesn't see the value of X, so isn't affected by cost reductions. Thus, if you spent {C}{C}{R}{R} on X, you get {C}{C}{R}{R} later even if X was 6.")
        ruling("2004-10-04", "Cards which are not actually in your hand can't be exiled by the Ice Cauldron.")
        ruling("2004-10-04", "If multiple cards are exiled by the Cauldron, the mana can only be used for the card that was exiled by the Cauldron when the most recent charge counter was put there.")
        ruling("2004-10-04", "The mana put in the Cauldron can only be used to cast the given spell, but you can add additional mana to a spell. This means you can pay part of the cost on one turn and the rest of it on the next turn.")
        ruling("2004-10-04", "You do not have to use any mana from the Cauldron when casting the spell if you don't want to. You don't even have to tap the Cauldron and draw the mana, you can just cast the spell using mana from somewhere else.")
        ruling("2004-10-04", "If multiple cards are exiled by the Cauldron, any one of them can be cast.")
        ruling("2004-10-04", "If the ability to exile a card with the Cauldron is countered, you do not lose the card since it is exiled during resolution.")
        ruling("2004-10-04", "It is possible to have more than one card exiled by the Cauldron. You can tap the Cauldron to remove the charge counter and whatever mana is on it but leave the card there. Later, you can tap it and put in mana and a charge counter to add another card.")
        ruling("2004-10-04", "X can be zero. This places a zero mana counter on the Cauldron.")
        ruling("2004-10-04", "You can only cast the spell when you could legally cast it normally. So no casting a sorcery on your opponent's turn.")
        ruling("2004-10-04", "The mana can be used to pay for additional costs to cast the spell.")
        ruling("2004-10-04", "If the Cauldron leaves the battlefield, you can still cast any cards it exiled as though they were in your hand. You just no longer have access to the mana you charged the Cauldron with.")
        ruling("2004-10-04", "Tapping the Cauldron for the mana is a mana ability.")
        ruling("2004-10-04", "Produces mana of the last type used to put a counter on itself, not via any other charge counters.")
    }
}
