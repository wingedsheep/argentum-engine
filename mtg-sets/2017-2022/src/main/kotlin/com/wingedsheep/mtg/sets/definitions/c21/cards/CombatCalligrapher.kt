package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackYou
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CombatCalligrapher = card("Combat Calligrapher") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Bird Cleric"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "Inklings can't attack you or planeswalkers you control.\n" +
        "Whenever a player attacks one of your opponents, that attacking player creates a tapped 2/1 white " +
        "and black Inkling creature token with flying that's attacking that opponent."

    keywords(Keyword.FLYING)

    staticAbility {
        ability = CantAttackYou(GroupFilter(GameObjectFilter.Permanent.withSubtype("Inkling")), coversPlaneswalkers = true)
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.attacksAPlayer(attacked = Player.EachOpponent)
        effect = Effects.CreateToken(
            power = 2,
            toughness = 1,
            colors = setOf(Color.WHITE, Color.BLACK),
            creatureTypes = setOf("Inkling"),
            keywords = setOf(Keyword.FLYING),
            tapped = true,
            attacking = true,
            controller = EffectTarget.PlayerRef(Player.ActivePlayer),
            attackedPlayer = EffectTarget.PlayerRef(Player.TriggeringPlayer),
            imageUri = "https://cards.scryfall.io/normal/front/c/9/c9deae5c-80d4-4701-b425-91853b7ee03b.jpg?1783927192",
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "14"
        artist = "Joseph Weston"
        imageUri = "https://cards.scryfall.io/normal/front/d/3/d3b9136e-7f71-40d5-bdfb-d710cd39912d.jpg?1783927609"
    }
}
