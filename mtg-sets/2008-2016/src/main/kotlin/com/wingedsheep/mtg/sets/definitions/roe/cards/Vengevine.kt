package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Vengevine
 * {2}{G}{G}
 * Creature — Elemental
 * 4/3
 * Haste
 * Whenever you cast a spell, if it's the second creature spell you cast this turn, you may return
 * this card from your graveyard to the battlefield.
 *
 * "Whenever you cast a spell, if it's the second creature spell you cast this turn" is
 * `Triggers.you.castsNth(2, Creature)`: the ordinal runs over the caster's creature-spell cast
 * history for the whole turn (casts, not resolutions — including ones made before Vengevine hit the
 * graveyard), and fires for the second only, never the third. The intervening "if" is a fact about
 * the triggering spell that can't stop being true by resolution, so folding it into the event is
 * exact. The ability functions only from the graveyard (`triggerZone = GRAVEYARD`), and the return
 * reads `fromZone = GRAVEYARD` with `sourceRequiredZone = GRAVEYARD`: if Vengevine has left the
 * graveyard before the trigger resolves, nothing happens.
 */
val Vengevine = card("Vengevine") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elemental"
    power = 4
    toughness = 3
    oracleText = "Haste\n" +
        "Whenever you cast a spell, if it's the second creature spell you cast this turn, you may " +
        "return this card from your graveyard to the battlefield."

    keywords(Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.you.castsNth(2, GameObjectFilter.Creature)
        triggerZone = Zone.GRAVEYARD
        effect = Effects.May(
            Effects.Move(EffectTarget.Self, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD),
            prompt = "Return Vengevine to the battlefield?",
            sourceRequiredZone = Zone.GRAVEYARD,
        )
        description = "Whenever you cast a spell, if it's the second creature spell you cast this turn, " +
            "you may return this card from your graveyard to the battlefield."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "212"
        artist = "Raymond Swanland"
        flavorText = "Leave but a shred of root and it will return, bursting with vigor."
        imageUri = "https://cards.scryfall.io/normal/front/5/1/51eb9f05-9d5a-4196-9329-626ce4793c42.jpg?1783941958"

        ruling(
            "2020-08-07",
            "An ability that triggers when a player casts a spell resolves before the spell that caused it " +
                "to trigger. It resolves even if that spell is countered."
        )
        ruling(
            "2020-08-07",
            "Vengevine's triggered ability works only if Vengevine is already in your graveyard as you " +
                "finish casting your second creature spell in a turn and if it remains there until the " +
                "triggered ability resolves."
        )
        ruling(
            "2020-08-07",
            "Vengevine's triggered ability checks the spells you cast over the course of the entire turn, " +
                "not just the ones you cast while Vengevine is in your graveyard. For example, if you cast a " +
                "creature spell, then Vengevine is put into your graveyard, then you cast another creature " +
                "spell, Vengevine's ability triggers."
        )
        ruling(
            "2020-08-07",
            "Vengevine's ability triggers only for the second creature spell you cast in a turn. It won't " +
                "trigger for the third, fourth, or so on. It also doesn't matter how many noncreature spells " +
                "you cast in a turn; the ability counts only the creature spells."
        )
    }
}
