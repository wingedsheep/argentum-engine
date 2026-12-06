package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Mimic Vat
 * {3}
 * Artifact
 *
 * Imprint — Whenever a nontoken creature dies, you may exile that card. If you do, return each other
 * card exiled with this artifact to its owner's graveyard.
 * {3}, {T}: Create a token that's a copy of a card exiled with this artifact. It gains haste. Exile it
 * at the beginning of the next end step.
 *
 * The imprint is the Mysterious Limousine swap over the Vat's linked-exile pile: snapshot the pile,
 * exile the dying card into it ([Effects.ExileLinkedToSource] on the triggering card — Koh's shape),
 * re-read the pile minus the snapshot, and only if that is non-empty ("if you do") send the snapshot
 * to its owners' graveyards. A card that already left the graveyard can't be exiled, so the old
 * imprint stays (2011-01-01 ruling). The trigger watches every player's creatures.
 *
 * The token reads the pile at resolution (the card there then, per the ruling). A melded pair can
 * leave two cards in the pile, so the controller chooses one; the choice is limited to permanent
 * cards because a token copy of an instant or sorcery card can't be created (2018-07-13 ruling).
 * "It gains haste" is a grant on the token, not a copy exception (the Flameshadow Conjuring shape),
 * and `exileAtStep` is a delayed trigger for the next end step whoever controls the token then.
 */
val MimicVat = card("Mimic Vat") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Imprint — Whenever a nontoken creature dies, you may exile that card. If you do, return " +
        "each other card exiled with this artifact to its owner's graveyard.\n" +
        "{3}, {T}: Create a token that's a copy of a card exiled with this artifact. It gains haste. " +
        "Exile it at the beginning of the next end step."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.nontoken()).dies()
        effect = Effects.May(
            Effects.Pipeline {
                val previouslyExiled = gather(CardSource.FromLinkedExile())
                run(Effects.Move(EffectTarget.TriggeringEntity, Zone.EXILE, fromZone = Zone.GRAVEYARD, linkToSource = true))
                val nowExiled = gather(CardSource.FromLinkedExile())
                val exiledThisWay = exclude(nowExiled, previouslyExiled)
                ifNotEmpty(exiledThisWay) {
                    move(previouslyExiled, CardDestination.ToZone(Zone.GRAVEYARD))
                }
            },
            descriptionOverride = "You may exile that card. If you do, return each other card exiled with " +
                "this artifact to its owner's graveyard."
        )
        description = "Imprint — Whenever a nontoken creature dies, you may exile that card. If you do, " +
            "return each other card exiled with this artifact to its owner's graveyard."
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap)
        effect = Effects.Pipeline(
            descriptionOverride = "Create a token that's a copy of a card exiled with this artifact. It gains " +
                "haste. Exile it at the beginning of the next end step."
        ) {
            val vatContents = gather(CardSource.FromLinkedExile())
            val copied = chooseExactly(
                1,
                from = vatContents,
                filter = GameObjectFilter.Permanent,
                prompt = "Choose a card exiled with Mimic Vat to copy"
            )
            run(
                Effects.CreateTokenCopyOfTarget(
                    target = copied.asTarget,
                    exileAtStep = Step.END
                )
            )
            run(
                Effects.ForEachInCollection(
                    CollectionSlot.CreatedTokens,
                    Effects.GrantKeyword(Keyword.HASTE, EffectTarget.IterationEntity, Duration.Permanent)
                )
            )
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "175"
        artist = "Matt Cavotta"
        imageUri = "https://cards.scryfall.io/normal/front/7/3/736fff86-2417-4a77-b8eb-be2d1d142a9f.jpg?1783941703"

        ruling(
            "2018-07-13",
            "If the creature that dies is an instant or sorcery card that's been manifested, Mimic Vat may " +
                "have a nonpermanent card exiled. You can't create a token that's a copy of a nonpermanent " +
                "card. No token is created in this case."
        )
        ruling(
            "2016-07-13",
            "If a melded permanent dies and triggers Mimic Vat's triggered ability, both of its component " +
                "cards are exiled. As Mimic Vat's second ability resolves, its controller chooses one of " +
                "those cards to make a token copy of."
        )
        ruling(
            "2011-01-01",
            "The imprint ability will trigger whenever a nontoken creature is put into any graveyard from " +
                "the battlefield, not just your graveyard."
        )
        ruling(
            "2011-01-01",
            "You may activate the second ability even if no card has been exiled with Mimic Vat. If no card " +
                "has been exiled with Mimic Vat by the time the ability resolves, no token will be created."
        )
        ruling(
            "2011-01-01",
            "The token created by the second ability will be a copy of whatever card is exiled with Mimic " +
                "Vat at the time the ability resolves. This might not be the same card that was exiled with " +
                "Mimic Vat at the time the ability was activated. It also might not be a creature card."
        )
        ruling(
            "2011-01-01",
            "Exiling the card as the first ability resolves is optional. If you choose not to exile it, or " +
                "you can't exile it because the card has somehow left the graveyard before the ability " +
                "resolves, the ability simply doesn't do anything as it resolves. Any card currently exiled " +
                "by Mimic Vat remains exiled."
        )
        ruling(
            "2011-01-01",
            "The token is exiled at the beginning of the next end step regardless of who controls it at " +
                "that time, whether the exiled card is still exiled at that time, or whether Mimic Vat is " +
                "still on the battlefield at that time."
        )
    }
}
