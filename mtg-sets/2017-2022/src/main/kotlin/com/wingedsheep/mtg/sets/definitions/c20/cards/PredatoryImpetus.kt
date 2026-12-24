package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Goaded
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.MustBeBlocked
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val PredatoryImpetus = card("Predatory Impetus") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +3/+3, must be blocked if able, and is goaded. (It attacks each combat if " +
        "able and attacks a player other than you if able.)"

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(3, 3)
    }

    staticAbility {
        ability = Goaded()
    }

    staticAbility {
        ability = MustBeBlocked(filter = GroupFilter.attachedCreature())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "62"
        artist = "Randy Vargas"
        imageUri = "https://cards.scryfall.io/normal/front/1/3/13c29179-99f4-4e02-bc04-2ffe6ca4a7c3.jpg?1783931209"
        ruling("2020-04-17", "Only one creature is required to block the enchanted creature. Other creatures may also block it and are free to block other creatures or not block at all.")
        ruling("2020-04-17", "If each creature the defending player controls can't block for any reason (such as being tapped), then the enchanted creature isn't blocked. If there's a cost associated with blocking the enchanted creature, the defending player isn't forced to pay that cost, so it doesn't have to be blocked in that case either.")
        ruling("2023-06-30", "If a creature you control has been goaded by multiple opponents, it must attack one of your opponents that hasn't goaded it, as that fulfills the maximum number of goad requirements. If a creature you control has been goaded by each of your opponents, the creature must attack an opponent (rather than a planeswalker or battle), but you choose which opponent it attacks.")
        ruling("2023-06-30", "If the creature doesn't meet any of the above exceptions and can attack, it must attack a player other than the controller of the spell or ability that goaded it if able. If the creature can't attack any of those players but could otherwise attack, it must attack a planeswalker an opponent controls, a battle an opponent controls, or a player who goaded it.")
        ruling("2023-06-30", "Attacking with a goaded creature doesn't cause it to stop being goaded. If there is an additional combat phase that turn, or if another player gains control of it before it stops being goaded, it must attack again if able.")
        ruling("2023-06-30", "If, during a player's declare attackers step, a creature that player controls that's been goaded is tapped, is affected by a spell or ability that says it can't attack, or hasn't been under that player's control continuously since the turn began (and doesn't have haste), then it doesn't attack. If there's a cost associated with having a creature attack a player, its controller isn't forced to pay that cost, so it doesn't have to attack that player.")
        ruling("2023-06-30", "Being goaded isn't an ability the creature has. Once it's been goaded, it must attack as detailed above even if it loses all abilities.")
    }
}
