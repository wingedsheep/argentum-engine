package com.wingedsheep.mtg.sets.definitions.lcc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val DuskLegionSergeant = card("Dusk Legion Sergeant") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Vampire Soldier"
    power = 2
    toughness = 2
    oracleText = "Menace\n" +
        "{1}{B}, Sacrifice this creature: Each nontoken Vampire creature you control gains persist until " +
        "end of turn. (When it dies, if it had no -1/-1 counters on it, return it to the battlefield under " +
        "its owner's control with a -1/-1 counter on it.)"

    keywords(Keyword.MENACE)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{B}"), Costs.SacrificeSelf)
        effect = Patterns.Group.grantKeywordToAll(Keyword.PERSIST, GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Vampire").nontoken()))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "48"
        artist = "Igor Kieryluk"
        imageUri = "https://cards.scryfall.io/normal/front/9/4/94c687bb-280f-43af-8618-2043fa090662.jpg?1783913921"
        ruling("2023-11-10", "If a creature has +1/+1 counters and -1/-1 counters on it, state-based actions remove the same number of each so that it has only one kind of those counters on it. A creature's persist ability can bring it back again if its -1/-1 counters are removed this way.")
        ruling("2023-11-10", "If a card with persist is removed from the graveyard after it dies but before the ability trigger resolves, it won't be returned to the battlefield.")
        ruling("2023-11-10", "If a creature with persist that has +1/+1 counters on it receives enough -1/-1 counters to cause it to be destroyed by lethal damage or put into its owner's graveyard for having 0 or less toughness, persist won't trigger and the card won't return to the battlefield. That's because persist checks the creature as it last existed on the battlefield, and it still had -1/-1 counters on it at that point.")
        ruling("2023-11-10", "Once persist returns the creature, it's considered a new object with no relation to the object that it was. Auras that were attached to it won't return to the battlefield. Equipment that was attached to it will remain unattached. Any counters that were on it won't be put on the new creature.")
    }
}
