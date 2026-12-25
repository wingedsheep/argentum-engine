package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BlimComedicGenius = card("Blim, Comedic Genius") {
    manaCost = "{2}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Legendary Creature — Imp"
    power = 4
    toughness = 3
    oracleText = "Flying\n" +
        "Whenever Blim deals combat damage to a player, that player gains control of target permanent you " +
        "control. Then each player loses life and discards cards equal to the number of permanents they " +
        "control but don't own."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        val permanent = target(TargetFilter(GameObjectFilter.Permanent.youControl()))
        val stolen = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.ownedByOpponent()).count()
        effect = Effects.GiveControl(permanent, EffectTarget.PlayerRef(Player.TriggeringPlayer)) then
            Effects.ForEachPlayer(Player.Each, Effects.LoseLife(stolen, EffectTarget.Controller) then Effects.Discard(stolen))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "272"
        artist = "Jason A. Engle"
        imageUri = "https://cards.scryfall.io/normal/front/3/d/3d8cd7dc-028a-4da2-b2a1-435d40cf48ca.jpg?1783928776"
        ruling("2020-11-10", "The control-change effect of Blim's ability lasts indefinitely. It doesn't wear off during the cleanup step, and it doesn't expire if Blim leaves the battlefield. In a multiplayer game, it does expire if the current controller leaves the game.")
        ruling("2020-11-10", "If the target permanent you control is an illegal target by the time Blim's ability tries to resolve, the ability doesn't resolve. The other player doesn't gain control of your permanent, and no one loses life or discards cards.")
        ruling("2020-11-10", "Players lose life and discard cards for all permanents they control but don't own, not just the ones they received from you.")
        ruling("2020-11-10", "The player who was dealt damage can't refuse your generous gift. That would be rude.")
        ruling("2020-11-10", "You choose which permanent the player gains control of, not the player who was dealt damage.")
    }
}
