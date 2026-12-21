package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.LifeLossFloor
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Fortune Thief — Time Spiral #156
 * {4}{R}
 * Creature — Human Rogue
 * 0/1
 * Damage that would reduce your life total to less than 1 reduces it to 1 instead.
 * Morph {R}{R}
 *
 * The same life-loss floor as Ali from Cairo: applied only on the damage → life-loss path
 * (`DamageUtils.applyLifeLossFloors`), so the damage itself is dealt in full (lifelink sees it)
 * and paying or losing life ignores it. Face down it has no abilities, and
 * `GameState.activeReplacementSource` drops a face-down permanent's printed replacements.
 */
val FortuneThief = card("Fortune Thief") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Rogue"
    power = 0
    toughness = 1
    oracleText = "Damage that would reduce your life total to less than 1 reduces it to 1 instead.\n" +
        "Morph {R}{R} (You may cast this card face down as a 2/2 creature for {3}. Turn it face up any time for its morph cost.)"

    replacementEffect(
        LifeLossFloor(
            floor = 1,
            appliesTo = EventPattern.LifeLossEvent(player = Player.You),
        )
    )

    morph = "{R}{R}"

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "156"
        artist = "Christopher Moeller"
        imageUri = "https://cards.scryfall.io/normal/front/c/8/c893bbb7-0589-4544-a488-f84f9aa1d058.jpg?1783943222"

        ruling("2018-03-16", "Fortune Thief's effect applies only if your life total is being reduced by damage. Other effects or costs (such as losing or paying life) can reduce your life total below 1 as normal.")
        ruling("2018-03-16", "Fortune Thief's effect is not a prevention effect. It stops unpreventable damage from reducing your life total below 1.")
        ruling("2018-03-16", "Fortune Thief doesn't change how much damage is dealt; it just changes how much life that damage makes you lose. Abilities such as lifelink will see the full amount of damage being dealt.")
        ruling("2018-03-16", "Fortune Thief won't prevent you from losing the game if your life total becomes 0 or less or if some other effect causes you to lose the game.")
        ruling("2018-03-16", "If your life total is less than 1 but you've somehow avoided losing the game, Fortune Thief's effect won't apply at all if you're dealt damage.")
    }
}
