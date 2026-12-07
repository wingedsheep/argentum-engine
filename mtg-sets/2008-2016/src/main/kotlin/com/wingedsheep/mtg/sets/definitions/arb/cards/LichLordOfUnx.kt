package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Lich Lord of Unx
 * {1}{U}{B}
 * Creature — Zombie Wizard
 * 2/2
 * {U}{B}, {T}: Create a 1/1 blue and black Zombie Wizard creature token.
 * {U}{U}{B}{B}: Target player loses X life and mills X cards, where X is the number of Zombies you
 * control.
 *
 *  - X is Graveborn Muse's count — every Zombie *permanent* you control (projected subtypes), read
 *    separately by each half at resolution, so it includes Lich Lord itself (ruling).
 */
val LichLordOfUnx = card("Lich Lord of Unx") {
    manaCost = "{1}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Creature — Zombie Wizard"
    power = 2
    toughness = 2
    oracleText = "{U}{B}, {T}: Create a 1/1 blue and black Zombie Wizard creature token.\n" +
        "{U}{U}{B}{B}: Target player loses X life and mills X cards, where X is the number of " +
        "Zombies you control."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}{B}"), Costs.Tap)
        effect = Effects.CreateToken(
            power = 1,
            toughness = 1,
            colors = setOf(Color.BLUE, Color.BLACK),
            creatureTypes = setOf("Zombie", "Wizard"),
            imageUri = "https://cards.scryfall.io/normal/front/b/d/bde17901-35fb-4045-8ba5-deab046cd44f.jpg?1783942408"
        )
        description = "Create a 1/1 blue and black Zombie Wizard creature token."
    }

    activatedAbility {
        cost = Costs.Mana("{U}{U}{B}{B}")
        val player = target(Targets.Player)
        val zombies = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.withSubtype("Zombie")).count()
        effect = Effects.LoseLife(zombies, player) then Patterns.Library.mill(zombies, player)
        description = "Target player loses X life and mills X cards, where X is the number of Zombies you control."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "24"
        artist = "Dave Allsop"
        imageUri = "https://cards.scryfall.io/normal/front/d/f/df38c422-7830-4f25-b74b-ed90b7047f53.jpg?1783942437"
        ruling(
            "2009-05-01",
            "The second ability counts all Zombies you control, not just the tokens put onto the battlefield " +
                "with the first ability. It will count Lich Lord of Unx itself if it's still under your control " +
                "and still a Zombie when the ability resolves."
        )
    }
}
