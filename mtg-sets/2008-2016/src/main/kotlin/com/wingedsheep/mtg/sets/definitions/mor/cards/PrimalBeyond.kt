package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AbilityCost
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.OnEnterRun
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.ManaRestriction

/**
 * "Spend this mana only to cast an Elemental spell or activate an ability of an Elemental."
 *
 * Crucible of the Spirit Dragon's shape: the spell side is any spell with the Elemental subtype
 * (Kindred Elemental spells included); the ability side is an Elemental *permanent*, because per
 * the 2008-04-01 ruling the mana can't pay for an ability of an Elemental source that isn't on the
 * battlefield. A creature type only appears on a creature or kindred object, so "a creature or
 * kindred source on the battlefield" plus "is an Elemental" is exactly "an ability of an Elemental".
 */
private val elementalSpend = ManaRestriction.AnyOf(
    listOf(
        ManaRestriction.SubtypeSpellsOnly(setOf("Elemental")),
        ManaRestriction.AllOf(
            listOf(
                ManaRestriction.AnyOf(
                    listOf(CardType.CREATURE, CardType.KINDRED).map { type ->
                        ManaRestriction.CardTypeSpellsOrAbilitiesOnly(
                            cardType = type,
                            allowSpells = false,
                            allowAbilities = true,
                            permanentSourcesOnly = true,
                        )
                    }
                ),
                ManaRestriction.SubtypeSpellsOrAbilitiesOnly("Elemental"),
            )
        ),
    )
)

/**
 * Primal Beyond
 * Land
 *
 * As this land enters, you may reveal an Elemental card from your hand. If you don't, this land
 * enters tapped.
 * {T}: Add {C}.
 * {T}: Add one mana of any color. Spend this mana only to cast an Elemental spell or activate an
 * ability of an Elemental.
 *
 * The reveal is Lorwyn's tribal-reveal shape (Wanderwine Hub, Rustic Clachan); the restricted mana
 * is [elementalSpend].
 */
val PrimalBeyond = card("Primal Beyond") {
    typeLine = "Land"
    colorIdentity = ""
    oracleText = "As this land enters, you may reveal an Elemental card from your hand. " +
        "If you don't, this land enters tapped.\n" +
        "{T}: Add {C}.\n" +
        "{T}: Add one mana of any color. Spend this mana only to cast an Elemental spell or " +
        "activate an ability of an Elemental."

    replacementEffect(
        OnEnterRun(
            Effects.MayRevealCardFromHand(
                filter = GameObjectFilter.Any.withSubtype("Elemental"),
                otherwise = Effects.EnterTapped(),
            )
        )
    )

    activatedAbility {
        cost = AbilityCost.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = AbilityCost.Tap
        effect = Effects.AddAnyColorMana(restriction = elementalSpend)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "149"
        artist = "Mark Tedin"
        imageUri = "https://cards.scryfall.io/normal/front/b/4/b4c28c1d-0ebf-4e95-8d0a-56be10cc0ef2.jpg?1783942773"
        ruling(
            "2008-04-01",
            "The mana can't be spent to activate activated abilities of Elemental sources that aren't on the battlefield (such as the reinforce ability of an Elemental card in your hand)."
        )
        ruling(
            "2008-04-01",
            "You can use the mana produced by Primal Beyond's last ability to pay an alternative cost (such as evoke) or additional cost incurred while casting an Elemental spell. It's not limited to just that spell's mana cost."
        )
    }
}
