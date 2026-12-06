package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PlayersCantCastSpells
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Iona, Shield of Emeria — Zendikar #13.
 *
 * {6}{W}{W}{W} Legendary Creature — Angel 7/7
 * Flying
 * As Iona enters, choose a color.
 * Your opponents can't cast spells of the chosen color.
 *
 * The color is an [EntersWithChoice] `COLOR` choice stored on Iona's `CastChoicesComponent`
 * (Diamond Mare's shape). The cast lock is the reused [PlayersCantCastSpells] scoped to each
 * opponent, filtered by [GameObjectFilter.sharingChosenColorWithSource]: the cast check evaluates
 * the filter with Iona as the source, so a spell that includes the chosen color among its colors
 * (a multicolored spell counts) can't be cast. Lands and abilities are untouched.
 */
val IonaShieldOfEmeria = card("Iona, Shield of Emeria") {
    manaCost = "{6}{W}{W}{W}"
    typeLine = "Legendary Creature — Angel"
    power = 7
    toughness = 7
    oracleText = "Flying\n" +
        "As Iona enters, choose a color.\n" +
        "Your opponents can't cast spells of the chosen color."

    keywords(Keyword.FLYING)

    replacementEffect(EntersWithChoice(ChoiceType.COLOR))

    staticAbility {
        ability = PlayersCantCastSpells(
            affected = Player.EachOpponent,
            spellFilter = GameObjectFilter.Any.sharingChosenColorWithSource(),
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "13"
        artist = "Jason Chan"
        flavorText = "No more shall the righteous cower before evil."
        imageUri = "https://cards.scryfall.io/normal/front/6/2/62458cfe-7231-4e09-b398-9c4d9330d08e.jpg?1783942173"
        ruling(
            "2009-10-01",
            "Iona's third ability includes permanent spells (artifacts, creatures, enchantments, and " +
                "planeswalkers), not just instant and sorcery spells. It does not include lands or abilities " +
                "(such as cycling or unearth).",
        )
        ruling(
            "2009-10-01",
            "Once the color is chosen, it's too late for opponents to respond by casting spells of that color. " +
                "Iona is not yet in the battlefield at the time the color is chosen, so, for example, there's no " +
                "way for an opponent to destroy it by casting Doom Blade if the chosen color is black.",
        )
    }
}
