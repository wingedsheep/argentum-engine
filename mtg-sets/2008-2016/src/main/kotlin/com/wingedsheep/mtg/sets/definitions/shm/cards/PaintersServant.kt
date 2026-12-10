package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantChosenColor
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Painter's Servant
 * {2}
 * Artifact Creature — Scarecrow
 * 1/3
 * As this creature enters, choose a color.
 * All cards that aren't on the battlefield, spells, and permanents are the chosen color in addition
 * to their other colors.
 *
 * [EntersWithChoice] locks the color in; [GrantChosenColor] adds it to every permanent (Layer 5) and,
 * with `offBattlefield = Player.Each`, to every player's spells and the cards they own in every other
 * zone. Its filter is [GameObjectFilter.Any] rather than `AllPermanents` so no card predicate keeps
 * instants and sorceries off the battlefield out of reach. The grant is additive, so a later
 * color-*setting* effect (Cerulean Wisps) overwrites it, as the ruling says.
 */
val PaintersServant = card("Painter's Servant") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Scarecrow"
    power = 1
    toughness = 3
    oracleText = "As this creature enters, choose a color.\n" +
        "All cards that aren't on the battlefield, spells, and permanents are the chosen color in addition to their other colors."

    replacementEffect(EntersWithChoice(ChoiceType.COLOR))

    staticAbility {
        ability = GrantChosenColor(filter = GroupFilter(GameObjectFilter.Any), offBattlefield = Player.Each)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "257"
        artist = "Mike Dringenberg"
        imageUri = "https://cards.scryfall.io/normal/front/b/e/be407a81-b25a-4e5d-845e-be0cc0d18db8.jpg?1783942710"
        ruling("2026-09-01", "This ability affects every card in every game zone, all tokens on the battlefield, and all spell copies on the stack, regardless of who controls or owns them.")
        ruling("2026-09-01", "This ability doesn't overwrite any previous colors. Rather, it adds another color.")
        ruling("2026-09-01", "The effects of multiple Painter's Servants are cumulative.")
        ruling("2026-09-01", "While Painter's Servant is on the battlefield, an effect that changes an object's colors will overwrite Painter's Servant's effect. For example, casting Cerulean Wisps on a creature will turn it blue, regardless of the color chosen for Painter's Servant.")
        ruling("2026-09-01", "If something affected by Painter's Servant is normally colorless, it will simply be the new color. It won't be both the new color and colorless.")
    }
}
