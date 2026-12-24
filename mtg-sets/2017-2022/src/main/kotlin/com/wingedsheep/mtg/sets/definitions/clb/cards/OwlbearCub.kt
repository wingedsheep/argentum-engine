package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.events.AttackPredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val OwlbearCub = card("Owlbear Cub") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Bird Bear"
    power = 3
    toughness = 3
    oracleText = "Mama's Coming — Whenever this creature attacks a player who controls eight or more lands, look at " +
        "the top eight cards of your library. You may put a creature card from among them onto the " +
        "battlefield tapped and attacking that player. Put the rest on the bottom of your library in a " +
        "random order."

    triggeredAbility {
        trigger = Triggers.self.attacks(setOf(AttackPredicate.DefenderIsPlayer))
        triggerRestriction = Conditions.CompareAmounts(DynamicAmounts.battlefield(Player.DefendingPlayer, GameObjectFilter.Land).count(), ComparisonOperator.GTE, DynamicAmounts.fixed(8))
        effect = Effects.Pipeline {
            val cards = gather(CardSource.TopOfLibrary(DynamicAmounts.fixed(8), Player.You))
            val (picked, rest) = chooseUpToSplit(1, cards, filter = GameObjectFilter.Creature)
            move(picked, CardDestination.ToZone(Zone.BATTLEFIELD, placement = ZonePlacement.TappedAndAttacking),
                attackDefender = EnteringAttackDefender.CONTROLLER_CHOOSES,
                attackedPlayer = EffectTarget.PlayerRef(Player.DefendingPlayer))
            toLibraryBottom(rest, order = CardOrder.Random)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "246"
        artist = "Ernanda Souza"
        imageUri = "https://cards.scryfall.io/normal/front/b/e/be177b66-dab3-47ef-bcdf-8d99eb57e19f.jpg?1783922707"
    }
}
