package com.wingedsheep.mtg.sets.definitions.afc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val DanseMacabre = card("Danse Macabre") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Each player sacrifices a nontoken creature of their choice. Roll a d20 and add the toughness of " +
        "the creature you sacrificed this way.\n" +
        "1—14 | Return a creature card put into a graveyard this way to the battlefield under your control.\n" +
        "15+ | Return up to two creature cards put into graveyards this way to the battlefield under your " +
        "control."

    spell {
        effect = Effects.Pipeline {
            val offerings = collectFrom(Player.Each) {
                val creatures = gather(GameObjectFilter.Creature.youControl().nontoken())
                chooseExactly(1, from = creatures, useTargetingUI = true, prompt = "Sacrifice a nontoken creature")
            }
            val yours = filter(offerings, GameObjectFilter.Creature.youControl())
            val bonus = storeNumber(DynamicAmounts.toughnessOf(yours.asTarget(0)))
            sacrifice(offerings)
            val roll = rollDiceResult(sides = 20, modifier = bonus.amount)
            val dead = filter(gather(CardSource.SacrificedThisWay), GameObjectFilter.Creature.currentlyIn(Zone.GRAVEYARD))
            ifThen(Conditions.CompareAmounts(roll.amount, ComparisonOperator.LT, 15)) {
                val creature = chooseExactly(1, from = dead, prompt = "Return a creature under your control")
                move(creature, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
            }
            ifThen(Conditions.CompareAmounts(roll.amount, ComparisonOperator.GTE, 15)) {
                val creatures = chooseUpTo(2, from = dead, prompt = "Return up to two creatures under your control")
                move(creatures, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "22"
        artist = "Randy Vargas"
        imageUri = "https://cards.scryfall.io/normal/front/5/1/5151b81b-6d10-40de-9e65-89923e4c03d9.jpg?1783926251"
        ruling("2021-07-23", "If a player sacrifices their commander this way, they won't be able to choose whether to put it into the command zone until after Danse Macabre has finished resolving. Notably, this means that the sacrificed commander is a legal choice for the spell's controller to return to the battlefield. If they choose it this way, it will stay on the battlefield under their control.")
        ruling("2021-07-23", "You add only the toughness of the creature you sacrificed this way, not the toughness of any creatures your opponent sacrificed. If you didn't sacrifice a creature this way, you will still roll a d20, but you will not add anything to the roll.")
        ruling("2021-07-23", "Starting with you and continuing in turn order, each player will choose which creature they will sacrifice. They will know the choices made by players before them in this order when they make that choice. The creatures are all sacrificed at the same time.")
        ruling("2021-07-23", "All creatures are chosen and sacrificed before the die is rolled. You don't get to see what the result of the die roll is before choosing which creature to sacrifice.")
    }
}
