package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Sulfur Elemental — Planar Chaos #108
 * {2}{R} · Creature — Elemental · 3/2 · Uncommon
 *
 * Flash
 * Split second
 * White creatures get +1/-1.
 *
 * Bad Moon's colour-group static with an asymmetric bonus. It has no "other", so a Sulfur
 * Elemental that becomes white gets +1/-1 itself; the group reads projected colour.
 */
val SulfurElemental = card("Sulfur Elemental") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental"
    power = 3
    toughness = 2
    oracleText = "Flash\n" +
        "Split second (As long as this spell is on the stack, players can't cast spells or activate " +
        "abilities that aren't mana abilities.)\n" +
        "White creatures get +1/-1."

    keywords(Keyword.FLASH, Keyword.SPLIT_SECOND)

    staticAbility {
        ability = ModifyStats(
            powerBonus = 1,
            toughnessBonus = -1,
            filter = GroupFilter(GameObjectFilter.Creature.withColor(Color.WHITE))
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "108"
        artist = "Dave Kendall"
        imageUri = "https://cards.scryfall.io/normal/front/4/9/49cba6fd-2474-400d-8568-33fe447abc7c.jpg?1783943146"
        ruling(
            "2021-03-19",
            "Because damage remains marked on a creature until the damage is removed as the turn ends, " +
                "nonlethal damage dealt to white creatures may become lethal if Sulfur Elemental enters the " +
                "battlefield during that turn."
        )
        ruling(
            "2021-03-19",
            "Players can't take actions between the time that Sulfur Elemental enters the battlefield and " +
                "the time state-based actions are performed."
        )
        ruling(
            "2021-03-19",
            "Players still get priority while a card with split second is on the stack; their options are " +
                "just limited to mana abilities and certain special actions."
        )
        ruling(
            "2021-03-19",
            "Players may turn face-down creatures face up while a spell with split second is on the stack."
        )
        ruling(
            "2021-03-19",
            "Split second doesn't stop triggered abilities from triggering, such as that of Chalice of the " +
                "Void. If one does, its controller puts it on the stack and chooses targets for it, if any. " +
                "Those abilities will resolve as normal."
        )
        ruling(
            "2021-03-19",
            "Casting a spell with split second won't affect spells and abilities that are already on the stack."
        )
        ruling(
            "2021-03-19",
            "If the resolution of a triggered ability involves casting a spell, that spell can't be cast if " +
                "a spell with split second is on the stack."
        )
        ruling(
            "2021-03-19",
            "After a spell with split second resolves (or otherwise leaves the stack), players may again cast " +
                "spells and activate abilities before the next object on the stack resolves."
        )
    }
}
