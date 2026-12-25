package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val MirkwoodTrapper = card("Mirkwood Trapper") {
    manaCost = "{1}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Creature — Elf Scout"
    power = 1
    toughness = 4
    oracleText = "Whenever a player attacks you, target attacking creature gets -2/-0 until end of turn.\n" +
        "Whenever a player attacks, if they aren't attacking you, that player chooses an attacking " +
        "creature. It gets +2/+0 until end of turn."

    triggeredAbility {
        trigger = Triggers.you.isAttacked()
        val t = target(TargetFilter.Creature.attacking())
        effect = Effects.ModifyStats(-2, 0, t)
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.attacks()
        interveningIf = Conditions.Not(Conditions.TriggeringAttackersAttackedPlayer())
        effect = Effects.ForEachPlayer(Player.TriggeringPlayer, Effects.Pipeline {
            val attackers = gather(GameObjectFilter.Creature.attacking())
            val chosen = chooseExactly(1, from = attackers, prompt = "Choose an attacking creature", useTargetingUI = true)
            run(Effects.ModifyStats(2, 0, chosen.asTarget))
        })
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "62"
        artist = "John Di Giovanni"
        flavorText = "Under the boughs of Mirkwood, there was deadly strife of Elves and evil beings."
        imageUri = "https://cards.scryfall.io/normal/front/c/a/ca079e59-4433-49c7-9001-abac20b776e4.jpg?1783916017"
        ruling("2023-06-16", "If a player is attacking a planeswalker you control or a battle you're protecting but not attacking you, Mirkwood Trapper's last ability will still trigger.")
    }
}
