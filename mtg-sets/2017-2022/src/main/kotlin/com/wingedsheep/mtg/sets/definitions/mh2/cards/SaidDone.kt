package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardLayout
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SaidDone = card("Said // Done") {
    colorIdentity = "U"
    layout = CardLayout.SPLIT

    face("Said") {
        manaCost = "{2}{U}"
        typeLine = "Sorcery"
        oracleText = "Return target instant or sorcery card from your graveyard to your hand."

        spell {
            val spellCard = target(TargetFilter.InstantOrSorceryInYourGraveyard)
            effect = Effects.ReturnToHand(spellCard)
        }
    }

    face("Done") {
        manaCost = "{3}{U}"
        typeLine = "Instant"
        oracleText = "Tap up to two target creatures. Those creatures don't untap during their controller's next untap step."

        spell {
            targets(TargetFilter.Creature, count = 2, minCount = 0)
            effect = Effects.ForEachTarget(
                Effects.Tap(EffectTarget.ContextTarget(0)),
                Effects.GrantKeyword(
                    AbilityFlag.DOESNT_UNTAP,
                    EffectTarget.ContextTarget(0),
                    Duration.UntilAfterAffectedControllersNextUntap()
                )
            )
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "60"
        artist = "Dallas Williams"
        imageUri = "https://cards.scryfall.io/normal/front/4/3/43ab3ed2-2b50-4488-a21f-60965222970a.jpg?1783926872"
        ruling("2022-12-08", "A split card's characteristics are a combination of its two halves while it is not on the stack. For example, Assault // Battery has a mana value of 5 while it is in your library. If an effect allows you to search your library for a card with mana value 4 or less, you can't find Assault // Battery.")
        ruling("2022-12-08", "If you copy a spell that's half of a split card, the copy copies that same half. For example, if you copy Assault, the copy is also Assault, not Battery.")
        ruling("2022-12-08", "To cast a split card, choose one of its halves to cast. There's no way to cast both halves of this split card.")
        ruling("2022-12-08", "If an effect allows you to cast a spell with certain characteristics, consider only the characteristics of the half you're casting. For example, if an effect allows you to cast a sorcery spell with mana value 2 or less from among cards in your graveyard, you could cast Assault this way, but not Battery.")
        ruling("2022-12-08", "Each split card is a single card. For example, if you discard a split card, you've discarded one card, not two. If an effect counts the number of sorcery cards in your graveyard, Assault // Battery counts once, not twice.")
        ruling("2022-12-08", "Each split card has two names. If an effect instructs you to choose a card name, you may choose one of those names, but not both.")
        ruling("2022-12-08", "Split cards have two card faces on a single card. The characteristics of the half you didn't cast are ignored while the spell is on the stack.")
    }
}
