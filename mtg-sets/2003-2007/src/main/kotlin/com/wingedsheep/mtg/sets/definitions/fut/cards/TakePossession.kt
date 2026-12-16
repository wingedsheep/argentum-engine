package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ControlEnchantedPermanent
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Take Possession — Future Sight #44
 * {5}{U}{U} · Enchantment — Aura · Rare
 *
 * Split second
 * Enchant permanent
 * You control enchanted permanent.
 *
 * [com.wingedsheep.mtg.sets.definitions.usg.cards.Confiscate] with split second.
 */
val TakePossession = card("Take Possession") {
    manaCost = "{5}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Split second (As long as this spell is on the stack, players can't cast spells or " +
        "activate abilities that aren't mana abilities.)\n" +
        "Enchant permanent\n" +
        "You control enchanted permanent."

    keywords(Keyword.SPLIT_SECOND)

    auraTarget = TargetObject(filter = TargetFilter.Permanent)

    staticAbility {
        ability = ControlEnchantedPermanent
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "44"
        artist = "Michael Phillippi"
        imageUri = "https://cards.scryfall.io/normal/front/7/8/78366049-4613-4cd1-aab0-308996926563.jpg?1783943119"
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
