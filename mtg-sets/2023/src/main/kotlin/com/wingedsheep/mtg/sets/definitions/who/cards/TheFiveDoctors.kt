package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.SearchDestination

val TheFiveDoctors = card("The Five Doctors") {
    manaCost = "{5}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Kicker {5} (You may pay an additional {5} as you cast this spell.)\n" +
        "Search your library and/or graveyard for up to five Doctor cards, reveal them, and put them into " +
        "your hand. If you search your library this way, shuffle. If this spell was kicked, put those " +
        "cards onto the battlefield instead of putting them into your hand."

    keywordAbility(KeywordAbility.kicker("{5}"))

    spell {
        effect = Effects.If(
            Conditions.WasKicked,
            Patterns.Library.searchLibraryAndOrGraveyard(GameObjectFilter.Any.withSubtype("Doctor"), count = 5, reveal = true, destination = SearchDestination.BATTLEFIELD),
            Patterns.Library.searchLibraryAndOrGraveyard(GameObjectFilter.Any.withSubtype("Doctor"), count = 5, reveal = true)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "101"
        artist = "JB Casacop"
        imageUri = "https://cards.scryfall.io/normal/front/a/d/ada5e97f-c079-445c-8071-1c2a6dd00001.jpg?1783914645"
        ruling("2023-10-13", "The Five Doctors can find any card with the Doctor creature type, not cards with the word \"Doctor\" in the name.")
        ruling("2024-11-08", "The kicker ability doesn't let you pay a kicker cost more than once.")
        ruling("2024-11-08", "If a spell's kicker cost was paid, the spell is \"kicked.\"")
        ruling("2024-11-08", "If you put a permanent with a kicker ability onto the battlefield without casting it, you can't kick it.")
        ruling("2024-11-08", "To determine a spell's total cost, start with the mana cost (or an alternative cost if another card's effect allows you to pay one instead), add any cost increases (such as kicker), then apply any cost reductions. The spell's mana value remains unchanged, no matter what the total cost to cast it was.")
        ruling("2024-11-08", "If you copy a kicked spell on the stack, the copy is also kicked. If the copied spell is a permanent spell, the token the copy of that spell becomes when it enters is also kicked.")
        ruling("2024-11-08", "If a card or token enters as a copy of a permanent, the new permanent isn't kicked, even if the original was.")
    }
}
