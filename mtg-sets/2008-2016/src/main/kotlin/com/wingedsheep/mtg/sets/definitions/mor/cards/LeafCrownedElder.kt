package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Leaf-Crowned Elder — Morningtide #128
 * {2}{G}{G} · Creature — Treefolk Shaman · 3/5
 *
 * Kinship — At the beginning of your upkeep, you may look at the top card of your library. If it
 * shares a creature type with this creature, you may reveal it. If you do, you may play that card
 * without paying its mana cost.
 *
 * Same kinship pipeline as Wolf-Skull Shaman (optional look, peek, optional reveal restricted to
 * cards sharing a creature type with the Elder). The payoff is a further "you may" around
 * [Effects.PlayFromCollectionWithoutPayingCost], the same primitive as Djinn of Wishes: the card
 * is played from the library while the ability resolves (ruling), so card-type timing is ignored;
 * a declined card simply stays on top of the library.
 */
val LeafCrownedElder = card("Leaf-Crowned Elder") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Treefolk Shaman"
    power = 3
    toughness = 5
    oracleText = "Kinship — At the beginning of your upkeep, you may look at the top card of your " +
        "library. If it shares a creature type with this creature, you may reveal it. If you do, " +
        "you may play that card without paying its mana cost."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.May(
            Effects.Pipeline {
                val looked = gather(CardSource.TopOfLibrary(1))
                val (revealed, _) = chooseUpToSplit(
                    1,
                    from = looked,
                    filter = GameObjectFilter.Any.sharingCreatureTypeWith(EffectTarget.Self),
                    prompt = "Reveal it so you may play it without paying its mana cost?",
                    selectedLabel = "Reveal",
                    remainderLabel = "Keep it hidden",
                    showAllCards = true,
                )
                ifNotEmpty(revealed) {
                    reveal(revealed)
                    run(
                        Effects.May(
                            Effects.PlayFromCollectionWithoutPayingCost(revealed),
                            descriptionOverride = "Play the revealed card without paying its mana cost"
                        )
                    )
                }
            },
            prompt = "Look at the top card of your library?",
        )
        description = "Kinship — At the beginning of your upkeep, you may look at the top card of " +
            "your library. If it shares a creature type with this creature, you may reveal it. If " +
            "you do, you may play that card without paying its mana cost."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "128"
        artist = "Wayne Reynolds"
        imageUri = "https://cards.scryfall.io/normal/front/c/6/c666dc97-8780-4982-b9e7-7d4a358f922c.jpg?1783942777"
        ruling(
            "2008-04-01",
            "You don't have to reveal the top card of your library, even if it shares a creature " +
                "type with the creature that has the kinship ability."
        )
        ruling(
            "2008-04-01",
            "After the kinship ability finishes resolving, the card you looked at remains on top of " +
                "your library."
        )
        ruling(
            "2008-04-01",
            "If you have multiple creatures with kinship abilities, each triggers and resolves " +
                "separately. You'll look at the same card for each one, unless you have some method " +
                "of shuffling your library or moving that card to a different zone."
        )
        ruling(
            "2008-04-01",
            "If the top card of your library is already revealed (due to Magus of the Future, for " +
                "example), you still have the option to reveal it or not as part of a kinship " +
                "ability's effect."
        )
        ruling(
            "2008-04-01",
            "You play the revealed card as part of the resolution of this ability. It's played from " +
                "your library, not your hand. You choose modes, pay additional costs, choose targets, " +
                "etc. for the card as normal when playing it. Any X in the mana cost will be 0. " +
                "Alternative costs can't be paid."
        )
    }
}
