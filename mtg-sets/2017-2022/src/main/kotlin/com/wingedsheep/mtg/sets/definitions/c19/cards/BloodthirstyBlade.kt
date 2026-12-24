package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Goaded
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BloodthirstyBlade = card("Bloodthirsty Blade") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +2/+0 and is goaded. (It attacks each combat if able and attacks a player " +
        "other than you if able.)\n" +
        "{1}: Attach this Equipment to target creature an opponent controls. Activate only as a sorcery."

    staticAbility {
        ability = ModifyStats(2, 0)
    }

    staticAbility {
        ability = Goaded()
    }

    activatedAbility {
        cost = Costs.Mana("{1}")
        val t = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.AttachEquipment(t)
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "53"
        artist = "Jason Kang"
        flavorText = "The weapon wields the hand that holds it."
        imageUri = "https://cards.scryfall.io/normal/front/4/2/42ceb92a-2f41-43d2-884b-b3362d611cfd.jpg?1783932796"
        ruling("2019-08-23", "You still control Bloodthirsty Blade while it's equipped to an opponent's creature. You can move it any time you could cast a sorcery; the equipped creature's controller can't.")
        ruling("2019-08-23", "Bloodthirsty Blade has no equip ability. There's normally no way to have it attached to your own creature, although certain combinations of other cards make this possible.")
        ruling("2023-06-30", "If the creature doesn't meet any of the above exceptions and can attack, it must attack a player other than the controller of the spell or ability that goaded it if able. If the creature can't attack any of those players but could otherwise attack, it must attack a planeswalker an opponent controls, a battle an opponent controls, or a player who goaded it.")
        ruling("2023-06-30", "Being goaded isn't an ability the creature has. Once it's been goaded, it must attack as detailed above even if it loses all abilities.")
        ruling("2023-06-30", "If a creature you control has been goaded by multiple opponents, it must attack one of your opponents that hasn't goaded it, as that fulfills the maximum number of goad requirements. If a creature you control has been goaded by each of your opponents, the creature must attack an opponent (rather than a planeswalker or battle), but you choose which opponent it attacks.")
        ruling("2023-06-30", "Attacking with a goaded creature doesn't cause it to stop being goaded. If there is an additional combat phase that turn, or if another player gains control of it before it stops being goaded, it must attack again if able.")
        ruling("2023-06-30", "If, during a player's declare attackers step, a creature that player controls that's been goaded is tapped, is affected by a spell or ability that says it can't attack, or hasn't been under that player's control continuously since the turn began (and doesn't have haste), then it doesn't attack. If there's a cost associated with having a creature attack a player, its controller isn't forced to pay that cost, so it doesn't have to attack that player.")
    }
}
