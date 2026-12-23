package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Sengir Nosferatu
 * {3}{B}{B}
 * Creature — Vampire
 * 4/4
 *
 * The Bat's ability doesn't target: its controller picks among every player's exiled cards of that
 * name as it resolves. `faceUp()` keeps out face-down exiled cards, which have no name.
 */
val SengirNosferatu = card("Sengir Nosferatu") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Vampire"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "{1}{B}, Exile this creature: Create a 1/2 black Bat creature token with flying. It has " +
        "\"{1}{B}, Sacrifice this token: Return an exiled card named Sengir Nosferatu to the " +
        "battlefield under its owner's control.\""

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{B}"), Costs.ExileSelf)
        effect = Effects.CreateToken(
            power = 1,
            toughness = 2,
            colors = setOf(Color.BLACK),
            creatureTypes = setOf("Bat"),
            keywords = setOf(Keyword.FLYING),
            activatedAbilities = listOf(
                grantedActivatedAbility {
                    cost = Costs.Composite(Costs.Mana("{1}{B}"), Costs.SacrificeSelf)
                    effect = Effects.Pipeline {
                        val exiled = gather(
                            Zone.EXILE,
                            Player.Each,
                            GameObjectFilter.Any.named("Sengir Nosferatu").faceUp(),
                        )
                        val chosen = chooseExactly(
                            1,
                            from = exiled,
                            prompt = "Choose an exiled Sengir Nosferatu to return to the battlefield",
                        )
                        move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD), underOwnersControl = true)
                    }
                    description = "{1}{B}, Sacrifice this token: Return an exiled card named Sengir " +
                        "Nosferatu to the battlefield under its owner's control."
                },
            ),
            // Time Spiral printed no token cards; this is Time Spiral Remastered's.
            imageUri = "https://cards.scryfall.io/normal/front/4/c/4c532e0f-8934-4ad3-bb1a-640abe946e10.jpg?1783927696",
        )
        description = "{1}{B}, Exile this creature: Create a 1/2 black Bat creature token with flying. " +
            "It has \"{1}{B}, Sacrifice this token: Return an exiled card named Sengir Nosferatu to " +
            "the battlefield under its owner's control.\""
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "128"
        artist = "Scott M. Fischer"
        imageUri = "https://cards.scryfall.io/normal/front/3/c/3cd9cc4c-708b-41cb-9cac-fd6d8ce9922d.jpg?1783943228"
        ruling(
            "2006-09-25",
            "The Sengir Nosferatu that the Bat token's ability returns to the battlefield doesn't have " +
                "to be the same one that created it, and it doesn't even have to be owned by the same player.",
        )
        ruling(
            "2007-05-01",
            "If the Nosferatu is copied (by Clone, for example) and then the copy is exiled by the first " +
                "activated ability, it won't be able to come back using the second activated ability, since " +
                "it's no longer named Sengir Nosferatu in the Exile zone.",
        )
    }
}
