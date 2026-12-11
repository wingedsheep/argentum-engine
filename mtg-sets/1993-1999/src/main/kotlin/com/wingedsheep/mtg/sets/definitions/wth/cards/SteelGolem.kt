package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PlayersCantCastSpells
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Steel Golem
 * {3}
 * Artifact Creature — Golem
 * 3/4
 * You can't cast creature spells.
 *
 * The cast prohibition turned inward (`affected = Player.You`), scoped to creature spells.
 * Putting creatures onto the battlefield without casting them is unaffected.
 */
val SteelGolem = card("Steel Golem") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Golem"
    oracleText = "You can't cast creature spells."
    power = 3
    toughness = 4

    staticAbility {
        ability = PlayersCantCastSpells(Player.You, spellFilter = GameObjectFilter.Creature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "157"
        artist = "Donato Giancola"
        flavorText = "\"Although I would give my life to protect Gerrard, my conscience will not let me take another's. There are many who would not hesitate.\"\n—Karn, silver golem"
        imageUri = "https://cards.scryfall.io/normal/front/9/a/9aa927e0-5a65-4ac1-8eca-c000bb8080e7.jpg?1783946713"
        ruling(
            "2008-04-01",
            "A \"creature spell\" is any spell with the type Creature, even if it has other types such as Artifact or Enchantment. Older cards of type Summon are also Creature spells."
        )
        ruling("2004-10-04", "You can put creatures onto the battlefield by means other than casting them.")
        ruling("2004-10-04", "Yes, this only affects you.")
    }
}
