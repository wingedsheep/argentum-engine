package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val SuddenSubstitution = card("Sudden Substitution") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Split second (As long as this spell is on the stack, players can't cast spells or activate " +
        "abilities that aren't mana abilities.)\n" +
        "Exchange control of target noncreature spell and target creature. Then the spell's controller may " +
        "choose new targets for it."

    keywords(Keyword.SPLIT_SECOND)

    spell {
        val spell = target(TargetFilter(GameObjectFilter.Noncreature, zone = Zone.STACK))
        val creature = target(TargetFilter.Creature)
        effect = Effects.ExchangeControl(spell, creature) then
            Effects.ForEachPlayer(Player.ControllerOf("the spell", spell), Effects.ChangeTriggeringObjectTargets(spell = spell))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "11"
        artist = "Noah Bradley"
        flavorText = "\"Bow before the might of—wait, what?\""
        imageUri = "https://cards.scryfall.io/normal/front/9/f/9f7983bf-2a3b-4428-8c01-35285f589da8.jpg?1783932812"
        ruling("2019-08-23", "If the target spell or the target creature is an illegal target as Sudden Substitution resolves, the exchange won't happen. If both targets are legal but are both controlled by the same player, the exchange won't happen.")
        ruling("2019-08-23", "If a permanent spell is exchanged this way, its new controller will control the permanent it becomes.")
        ruling("2019-08-23", "A mana ability is an ability that produces mana, not an ability that costs mana.")
        ruling("2019-08-23", "In a multiplayer game, if the controller of one of the objects leaves the game after Sudden Substitution resolves, the effect that gave them control of the spell or permanent expires. If the spell is still on the stack, the player who gains control of it this way can't choose new targets for it.")
        ruling("2019-08-23", "If the exchange doesn't happen but the spell is still a legal target, its controller may choose new targets for it.")
        ruling("2019-08-23", "The exchange lasts indefinitely. It doesn't expire for the spell if the creature changes zones or leaves the game, or vice versa.")
        ruling("2019-08-23", "The noncreature spell is still on the stack after exchanging control, and the creature is still on the battlefield.")
        ruling("2021-03-19", "After a spell with split second resolves (or otherwise leaves the stack), players may again cast spells and activate abilities before the next object on the stack resolves.")
        ruling("2021-03-19", "Players still get priority while a card with split second is on the stack; their options are just limited to mana abilities and certain special actions.")
        ruling("2021-03-19", "Split second doesn't stop triggered abilities from triggering, such as that of Chalice of the Void. If one does, its controller puts it on the stack and chooses targets for it, if any. Those abilities will resolve as normal.")
        ruling("2021-03-19", "Players may turn face-down creatures face up while a spell with split second is on the stack.")
        ruling("2021-03-19", "If the resolution of a triggered ability involves casting a spell, that spell can't be cast if a spell with split second is on the stack.")
        ruling("2021-03-19", "Casting a spell with split second won't affect spells and abilities that are already on the stack.")
    }
}
