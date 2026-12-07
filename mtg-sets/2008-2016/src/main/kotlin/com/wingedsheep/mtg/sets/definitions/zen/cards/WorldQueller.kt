package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.ofChosenCardTypeFromVariable
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.OptionType
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * World Queller — {3}{W}{W} Creature — Avatar 4/4 (ZEN #39).
 *
 * "At the beginning of your upkeep, you may choose a card type. If you do, each player sacrifices
 * a permanent of their choice of that type."
 *
 * The printed "you may" is the trigger's `optional = true`; the type is chosen on resolution and
 * the edict's filter reads it from the pipeline. Each player chooses in APNAP order, then every
 * chosen permanent is sacrificed at once.
 */
val WorldQueller = card("World Queller") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Avatar"
    power = 4
    toughness = 4
    oracleText = "At the beginning of your upkeep, you may choose a card type. If you do, each player " +
        "sacrifices a permanent of their choice of that type."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        optional = true
        effect = Effects.Pipeline {
            val type = chooseOption(OptionType.CARD_TYPE)
            run(
                Effects.Sacrifice(
                    GameObjectFilter.Permanent.ofChosenCardTypeFromVariable(type),
                    1,
                    EffectTarget.PlayerRef(Player.Each)
                )
            )
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "39"
        artist = "James Paick"
        imageUri = "https://cards.scryfall.io/normal/front/1/3/134ff41d-1645-4d3a-94b6-e13a30dedb8e.jpg?1783942168"
        ruling("2013-07-01", "You may choose any card type. Choosing anything other than artifact, battle, creature, enchantment, kindred, land, or planeswalker will result in no permanents being sacrificed, though, since these are the only types permanents can have.")
        ruling("2009-10-01", "You don't choose a card type until the ability resolves. Once you choose a type, it's too late for players to respond.")
        ruling("2009-10-01", "First you choose which permanent you'll sacrifice (if you control any of the chosen type), then each other player in turn order does the same, then all chosen permanents are sacrificed at the same time.")
    }
}
