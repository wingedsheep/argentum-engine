package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.KeywordGrantReach
import com.wingedsheep.sdk.scripting.PlayersCantCastSpells
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Teferi, Mage of Zhalfir — {2}{U}{U}{U} Legendary Creature — Human Wizard 3/4
 *
 * The creature cards really have flash, so "a spell with flash" (Slitherwisp) sees it, unlike an "as
 * though it had flash" permission. The lock is Teferi, Time Raveler's.
 */
val TeferiMageOfZhalfir = card("Teferi, Mage of Zhalfir") {
    manaCost = "{2}{U}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Wizard"
    power = 3
    toughness = 4
    oracleText = "Flash\n" +
        "Creature cards you own that aren't on the battlefield have flash.\n" +
        "Each opponent can cast spells only any time they could cast a sorcery."

    keywords(Keyword.FLASH)

    staticAbility {
        ability = GrantKeyword(
            Keyword.FLASH,
            GroupFilter(GameObjectFilter.Creature),
            reach = KeywordGrantReach.OWNED_CARDS_OFF_BATTLEFIELD,
        )
    }

    staticAbility {
        ability = PlayersCantCastSpells(
            affected = Player.EachOpponent,
            condition = Conditions.Not(Conditions.CouldCastSorcery),
            conditionFromCaster = true,
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "83"
        artist = "D. Alexander Gregory & Jeremy Jarvis"
        flavorText = "To save this plane, he must forsake all others."
        imageUri = "https://cards.scryfall.io/normal/front/3/c/3c0145f6-4e27-49e7-9ef6-bac6fa3de26d.jpg?1783943239"
        ruling("2021-03-19", "While you control Teferi, you may exile creature cards in your hand with suspend any time you could cast an instant.")
        ruling("2021-03-19", "If a spell on the stack has split second while you control Teferi, you can't suspend creature cards since split second stops you from casting them, even though suspending them is a special action.")
        ruling("2021-03-19", "Teferi's last ability means that in order for an opponent to cast a spell, it must be that opponent's turn, during a main phase, and the stack must be empty. This is true even if a rule or effect allows a sorcery to be cast at another time.")
        ruling("2021-03-19", "If a spell or ability lets an opponent cast a spell as part of its effect (such as suspend and rebound do), that opponent can't cast that spell since the resolving ability is still on the stack. This is true even if the spell is an instant.")
        ruling("2021-03-19", "If an effect allows an opponent to cast spells any time they could cast an instant (for example, if your opponent also controls Teferi), the restriction of Teferi's last ability takes precedence over that permission.")
    }
}
