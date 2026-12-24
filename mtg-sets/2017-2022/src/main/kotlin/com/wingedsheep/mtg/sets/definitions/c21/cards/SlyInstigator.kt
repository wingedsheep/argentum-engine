package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SlyInstigator = card("Sly Instigator") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard"
    power = 2
    toughness = 4
    oracleText = "{U}, {T}: Until your next turn, target creature an opponent controls can't be blocked. Goad that " +
        "creature. (Until your next turn, that creature attacks each combat if able and attacks a player " +
        "other than you if able.)"

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}"), Costs.Tap)
        val t = target(TargetFilter.Creature.opponentControls())
        effect = Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, t, Duration.UntilYourNextTurn) then
            Effects.Goad(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "32"
        artist = "Justine Cruz"
        flavorText = "\"Me? I'm just an innocent bystander!\""
        imageUri = "https://cards.scryfall.io/normal/front/7/2/72f0773c-e2cf-435e-945c-51c7f834a6a6.jpg?1783927602"
        ruling("2021-04-16", "If you leave the game, any creatures you've goaded remain goaded until your next turn would have begun. They don't immediately stop being goaded and don't remain goaded indefinitely.")
        ruling("2021-04-16", "Once a creature an opponent controls has been legally blocked, activating Sly Instigator's ability won't change or undo that block.")
        ruling("2023-06-30", "If, during a player's declare attackers step, a creature that player controls that's been goaded is tapped, is affected by a spell or ability that says it can't attack, or hasn't been under that player's control continuously since the turn began (and doesn't have haste), then it doesn't attack. If there's a cost associated with having a creature attack a player, its controller isn't forced to pay that cost, so it doesn't have to attack that player.")
        ruling("2023-06-30", "If the creature doesn't meet any of the above exceptions and can attack, it must attack a player other than the controller of the spell or ability that goaded it if able. If the creature can't attack any of those players but could otherwise attack, it must attack a planeswalker an opponent controls, a battle an opponent controls, or a player who goaded it.")
        ruling("2023-06-30", "Attacking with a goaded creature doesn't cause it to stop being goaded. If there is an additional combat phase that turn, or if another player gains control of it before it stops being goaded, it must attack again if able.")
        ruling("2023-06-30", "If a creature you control has been goaded by multiple opponents, it must attack one of your opponents that hasn't goaded it, as that fulfills the maximum number of goad requirements. If a creature you control has been goaded by each of your opponents, the creature must attack an opponent (rather than a planeswalker or battle), but you choose which opponent it attacks.")
        ruling("2023-06-30", "Being goaded isn't an ability the creature has. Once it's been goaded, it must attack as detailed above even if it loses all abilities.")
    }
}
