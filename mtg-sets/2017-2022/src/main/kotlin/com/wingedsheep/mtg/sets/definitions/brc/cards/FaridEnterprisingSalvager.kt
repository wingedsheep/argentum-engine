package com.wingedsheep.mtg.sets.definitions.brc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FaridEnterprisingSalvager = card("Farid, Enterprising Salvager") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Soldier"
    power = 3
    toughness = 3
    oracleText = "Whenever a nontoken artifact you control is put into a graveyard from the battlefield, create a " +
        "colorless artifact token named Scrap.\n" +
        "{1}{R}, Sacrifice an artifact: Choose one —\n" +
        "• Put a +1/+1 counter on Farid. It gains menace until end of turn.\n" +
        "• Goad target creature.\n" +
        "• Discard a card, then draw a card."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Artifact.nontoken().youControl()).dies()
        effect = Effects.CreateScrap()
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{R}"), Costs.Sacrifice(GameObjectFilter.Artifact))
        effect = ModalEffect.chooseOne(
            mode("Put a +1/+1 counter on Farid. It gains menace until end of turn") {
                effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self) then
                    Effects.GrantKeyword(Keyword.MENACE, EffectTarget.Self)
            },
            mode("Goad target creature") {
                val creature = target(TargetFilter.Creature)
                effect = Effects.Goad(creature)
            },
            mode("Discard a card, then draw a card") {
                effect = Effects.Discard(1) then Effects.DrawCards(1)
            }
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "13"
        artist = "Bruno Biazotto"
        imageUri = "https://cards.scryfall.io/normal/front/0/0/003367c7-6cb8-4451-8349-76ce5d21e367.jpg?1783919718"
        ruling("2022-10-14", "The token's name is Scrap, and it has no abilities.")
        ruling("2023-06-30", "If a creature you control has been goaded by multiple opponents, it must attack one of your opponents that hasn't goaded it, as that fulfills the maximum number of goad requirements. If a creature you control has been goaded by each of your opponents, the creature must attack an opponent (rather than a planeswalker or battle), but you choose which opponent it attacks.")
        ruling("2023-06-30", "If the creature doesn't meet any of the above exceptions and can attack, it must attack a player other than the controller of the spell or ability that goaded it if able. If the creature can't attack any of those players but could otherwise attack, it must attack a planeswalker an opponent controls, a battle an opponent controls, or a player who goaded it.")
        ruling("2023-06-30", "Attacking with a goaded creature doesn't cause it to stop being goaded. If there is an additional combat phase that turn, or if another player gains control of it before it stops being goaded, it must attack again if able.")
        ruling("2023-06-30", "Being goaded isn't an ability the creature has. Once it's been goaded, it must attack as detailed above even if it loses all abilities.")
        ruling("2023-06-30", "If, during a player's declare attackers step, a creature that player controls that's been goaded is tapped, is affected by a spell or ability that says it can't attack, or hasn't been under that player's control continuously since the turn began (and doesn't have haste), then it doesn't attack. If there's a cost associated with having a creature attack a player, its controller isn't forced to pay that cost, so it doesn't have to attack that player.")
    }
}
