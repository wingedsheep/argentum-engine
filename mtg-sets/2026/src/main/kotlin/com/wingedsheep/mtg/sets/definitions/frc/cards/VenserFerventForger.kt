package com.wingedsheep.mtg.sets.definitions.frc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val VenserFerventForger = card("Venser, Fervent Forger") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Sorcerer"
    power = 5
    toughness = 3
    oracleText = "Flash\n" +
        "When Venser enters, choose one —\n" +
        "• Copy target instant or sorcery spell an opponent controls twice. You may choose new targets for " +
        "the copies.\n" +
        "• Create two tokens that are copies of target permanent an opponent controls. They gain haste. At " +
        "the beginning of the next end step, sacrifice them."

    keywords(Keyword.FLASH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = ModalEffect.chooseOne(
            mode("Copy target instant or sorcery spell an opponent controls twice") {
                val spell = target(TargetFilter(GameObjectFilter.InstantOrSorcery.opponentControls(), zone = Zone.STACK))
                effect = Effects.CopyTargetSpell(spell, copies = DynamicAmounts.fixed(2))
            },
            mode("Create two token copies of target permanent an opponent controls") {
                val permanent = target(TargetFilter(GameObjectFilter.Permanent.opponentControls()))
                effect = Effects.CreateTokenCopyOfTarget(permanent, count = 2, sacrificeAtStep = Step.END) then
                    Effects.ForEachInCollection(
                        CollectionSlot.CreatedTokens,
                        Effects.GrantKeyword(Keyword.HASTE, EffectTarget.IterationEntity, Duration.Permanent)
                    )
            }
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "9"
        artist = "Borja Pindado"
        imageUri = "https://cards.scryfall.io/normal/front/0/d/0de6353b-5c19-40f7-951a-2b600db21846.jpg?1790242646"
        ruling("2026-08-21", "If the copied permanent has {X} in its mana cost, X is considered to be 0.")
        ruling("2026-08-21", "The tokens see each other enter the battlefield. If any of them have a triggered ability that triggers whenever a creature enters, they'll trigger for one another.")
        ruling("2026-08-21", "The tokens copy exactly what was printed on the original permanent and nothing else (unless that permanent is copying something else or is a token; see below). They don't copy whether that permanent is tapped or untapped, whether it has any counters on it or Auras and Equipment attached to it, or any non-copy effects that have changed its power, toughness, types, color, and so on.")
        ruling("2026-08-21", "If the copied permanent is a token, the tokens created by Venser's ability copy the original characteristics of that token as stated by the effect that put that token onto the battlefield.")
        ruling("2026-08-21", "The copies of the target spell are created on the stack, so they're not \"cast.\" Abilities that trigger when a player casts a spell won't trigger.")
        ruling("2026-08-21", "Any enters-the-battlefield abilities of the copied permanent will trigger when the tokens enter the battlefield. Any \"as [this permanent] enters\" or \"[this permanent] enters with\" abilities of the copied permanent will also work.")
        ruling("2026-08-21", "If the copied permanent is copying something else (for example, if the copied permanent is a Clone), then the tokens enter the battlefield as whatever that permanent copied.")
        ruling("2026-08-21", "If the spell that's copied is modal (that is, it says \"Choose one —\" or the like), the copies will have the same mode or modes. You can't choose different ones.")
        ruling("2026-08-21", "You can't choose to pay any additional costs for a copied spell. However, effects based on any additional costs that were paid for the original spell are copied as though those same costs were paid for the copy too.")
        ruling("2026-08-21", "If the copied spell divides damage or distributes counters among a number of targets, the division and number of targets can't be changed. If you choose new targets, you must choose the same number of targets.")
        ruling("2026-08-21", "Any choices made when the spell resolves won't have been made yet when it's copied. Any such choices will be made separately when the copies resolve.")
        ruling("2026-08-21", "The copies will have the same targets as the spell they're copying unless you choose new ones. You may change any number of the targets, including all of them or none of them. If, for one of the targets, you can't choose a new legal target, then it remains unchanged (even if the current target is illegal).")
        ruling("2026-08-21", "If the spell that's copied has an X whose value was determined as it was cast, the copies have the same value of X.")
    }
}
