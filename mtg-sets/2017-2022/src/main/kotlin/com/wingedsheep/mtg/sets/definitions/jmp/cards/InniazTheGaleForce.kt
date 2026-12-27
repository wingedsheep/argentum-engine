package com.wingedsheep.mtg.sets.definitions.jmp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.references.SeatDirection
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val InniazTheGaleForce = card("Inniaz, the Gale Force") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "UW"
    typeLine = "Legendary Creature — Djinn"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "{2}{W/U}: Attacking creatures with flying get +1/+1 until end of turn. ({W/U} can be paid with either {W} or {U}.)\n" +
        "Whenever three or more creatures you control with flying attack, each player gains control of a nonland permanent of your choice controlled by the player to their right."

    keywords(Keyword.FLYING)

    val flyers = GameObjectFilter.Creature.withKeyword(Keyword.FLYING)
    activatedAbility {
        cost = Costs.Mana("{2}{W/U}")
        effect = Patterns.Group.modifyStatsForAll(1, 1, GroupFilter(flyers.attacking()))
    }

    triggeredAbility {
        trigger = Triggers.you.attacks(with = flyers.youControl(), minAttackers = 3)
        effect = Effects.Pipeline {
            // One chooser for the whole table. Finish choosing before changing any control.
            val chosen = collectFrom(Player.EachStartingWithYou) {
                val permanents = gather(GameObjectFilter.NonlandPermanent, player = Player.You)
                chooseExactly(
                    1, permanents, chooser = Chooser.SourceController,
                    prompt = "Choose a nonland permanent to pass to its controller's left",
                    useTargetingUI = true
                )
            }
            val recipient = Player.Neighbor(SeatDirection.LEFT, from = Player.ControllerOfIterationEntity)
            run(Effects.ForEachInCollection(
                chosen, Effects.GiveControl(EffectTarget.IterationEntity, EffectTarget.PlayerRef(recipient))
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "12"
        artist = "Livia Prima"
        imageUri = "https://cards.scryfall.io/normal/front/b/2/b238485f-ef67-4295-892b-a10235368f74.jpg?1783930506"
        ruling("2020-06-23", "In a two-player game, you exchange control of two permanents of your choice with your opponent.")
        ruling("2020-06-23", "Inniaz’s ability triggers just once, no matter how many creatures with flying attack beyond the third.")
        ruling("2020-06-23", "The control-change effect of Inniaz’s last ability lasts indefinitely. It doesn’t wear off during the cleanup step, and it doesn’t expire if Inniaz leaves the battlefield. In a multiplayer game, a player who leaves the game takes back their permanent and gives back the one they took.")
        ruling("2020-06-23", "Inniaz’s ability resolves before blockers are chosen.")
        ruling("2020-06-23", "In a Two-Headed Giant game, Inniaz’s ability ignores who’s on which team. The leftmost player on each team gains control of a teammate’s permanent, and the rightmost player gains one from the opposing team’s leftmost player. If your teammate gains control of an attacking creature this way, it’s still removed from combat.")
        ruling("2020-06-23", "Inniaz’s ability resolves even if some or all of the attacking creatures lose flying or leave combat before it resolves.")
        ruling("2020-06-23", "You choose the permanents to be blown over to other players while Inniaz’s ability is resolving. No player may take actions between the time you make the choices and the time control changes.")
        ruling("2020-06-23", "If any player controls no nonland permanents, the player to their left doesn’t gain control of anything.")
        ruling("2020-06-23", "If you give away a creature you control with flying that attacked, it’s removed from combat. It will still be tapped if it was tapped, so it won’t be able to block.")
    }
}
