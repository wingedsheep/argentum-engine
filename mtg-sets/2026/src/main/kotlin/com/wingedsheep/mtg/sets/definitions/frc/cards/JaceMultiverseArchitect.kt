package com.wingedsheep.mtg.sets.definitions.frc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackYou
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val JaceMultiverseArchitect = card("Jace, Multiverse Architect") {
    manaCost = "{1}{W}{U}{B}{R}"
    colorIdentity = "WUBR"
    typeLine = "Legendary Planeswalker — Jace"
    oracleText = "At the beginning of combat on each opponent's turn, they may pay {2}. If they don't, creatures " +
        "they control can't attack Jaces you control this turn.\n" +
        "+1: Draw two cards, then put a card from your hand on the bottom of your library.\n" +
        "−3: Exile another target planeswalker or creature you control. Reveal cards from the top of your " +
        "library until you reveal a creature or planeswalker card. Put that card onto the battlefield and " +
        "the rest on the bottom of your library in a random order.\n" +
        "Jace, Multiverse Architect can be your commander."

    startingLoyalty = 4

    triggeredAbility {
        trigger = Triggers.anOpponent.beginningOf(Step.BEGIN_COMBAT)
        effect = Effects.MayPay(
            cost = Effects.PayDynamicMana(DynamicAmounts.fixed(2), Player.ActivePlayer),
            decisionMaker = EffectTarget.PlayerRef(Player.ActivePlayer),
            then = Effects.Nothing,
            otherwise = Effects.GrantStaticAbility(
                CantAttackYou(
                    filter = GroupFilter(GameObjectFilter.Creature.controlledByActivePlayer()),
                    planeswalkersOnly = GameObjectFilter.Planeswalker.withSubtype("Jace")
                ),
                EffectTarget.Controller
            ),
            descriptionOverride = "Pay {2} to allow your creatures to attack Jaces this turn?"
        )
    }

    loyaltyAbility(+1) {
        effect = Effects.DrawCards(2) then Effects.Pipeline {
            val card = chooseExactly(1, gather(Zone.HAND), prompt = "Choose a card to put on the bottom of your library")
            toLibraryBottom(card)
        }
    }

    loyaltyAbility(-3) {
        val t = target(TargetFilter((GameObjectFilter.Planeswalker or GameObjectFilter.Creature).youControl(), excludeSelf = true))
        effect = Effects.Exile(t) then Effects.Pipeline {
            val (hit, revealed) = gatherUntilMatch(GameObjectFilter.Creature or GameObjectFilter.Planeswalker)
            reveal(revealed)
            move(hit, CardDestination.ToZone(Zone.BATTLEFIELD))
            toLibraryBottom(exclude(revealed, hit), order = CardOrder.Random)
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "1"
        artist = "Volkan Baǵa"
        imageUri = "https://cards.scryfall.io/normal/front/5/5/55cd03d9-2535-4cf3-a8b2-1418e1190f4a.jpg?1789644316"
    }
}
