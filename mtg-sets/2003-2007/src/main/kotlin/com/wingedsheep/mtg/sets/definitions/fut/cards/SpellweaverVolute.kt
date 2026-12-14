package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Spellweaver Volute
 * {3}{U}{U}
 * Enchantment — Aura
 * Enchant instant card in a graveyard
 * Whenever you cast a sorcery spell, copy the enchanted instant card. You may cast the copy without
 * paying its mana cost. If you do, exile the enchanted card and attach this Aura to another instant
 * card in a graveyard.
 *
 * The copy is made in the graveyard and cast from there (CR 707.12); one that isn't cast ceases to
 * exist. The new host is chosen, not targeted, from every graveyard. With no other instant card left
 * the Aura stays attached to nothing and goes to its owner's graveyard (CR 704.5m).
 */
val SpellweaverVolute = card("Spellweaver Volute") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant instant card in a graveyard\n" +
        "Whenever you cast a sorcery spell, copy the enchanted instant card. You may cast the copy without " +
        "paying its mana cost. If you do, exile the enchanted card and attach this Aura to another instant " +
        "card in a graveyard."

    auraTarget = TargetObject(filter = TargetFilter(GameObjectFilter.Instant, zone = Zone.GRAVEYARD))

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Sorcery)
        effect = Effects.Pipeline {
            val copy = copyCard(EffectTarget.EnchantedPermanent)
            ifNotEmpty(copy) {
                run(Effects.May(
                    Effects.Pipeline {
                        // Which half, for a split card (CR 709.3); any other copy is taken as it is.
                        val spell = chooseSpell(copy, required = true)
                        run(Effects.IfYouDo(
                            action = Effects.CastFromCollectionWithoutPayingCost(spell, storeCastTo = "castCopy"),
                            then = Effects.Move(
                                EffectTarget.EnchantedPermanent, Zone.EXILE, fromZone = Zone.GRAVEYARD
                            ) then Effects.AttachToChosenHost(
                                EffectTarget.Self,
                                hostFilter = GameObjectFilter.Instant,
                                hostZone = Zone.GRAVEYARD
                            ),
                            successCriterion = SuccessCriterion.CollectionNonEmpty("castCopy"),
                        ))
                    },
                    descriptionOverride = "You may cast the copy of the enchanted card without paying its mana cost. " +
                        "If you do, exile the enchanted card and attach Spellweaver Volute to another instant card " +
                        "in a graveyard.",
                ))
            }
        }
        description = "Whenever you cast a sorcery spell, copy the enchanted instant card. You may cast the " +
            "copy without paying its mana cost. If you do, exile the enchanted card and attach this Aura to " +
            "another instant card in a graveyard."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "59"
        artist = "Bud Cook"
        imageUri = "https://cards.scryfall.io/normal/front/7/9/79cc73ea-3f07-4d11-9961-dc31ac598b73.jpg?1783943116"
        ruling(
            "2007-05-01",
            "If the enchanted card changes zones (due to being cast with flashback, or being exiled with Cremate, " +
                "for example), Spellweaver Volute \"falls off\" and is put into its owner's graveyard as a " +
                "state-based action."
        )
        ruling(
            "2007-05-01",
            "When you cast a sorcery spell, Spellweaver Volute's ability triggers. It will make a copy of the " +
                "enchanted card. The copy will exist in the graveyard. You'll have the option to cast the copy. If " +
                "you don't, the copy remains in the graveyard and ceases to exist the next time state-based actions " +
                "are checked. If you do cast the copy, the copy is cast from the graveyard. After you finish " +
                "casting it, the enchanted card is exiled and you must choose a new instant card in a graveyard " +
                "to attach Spellweaver Volute to. If you can't, Spellweaver Volute remains on the battlefield " +
                "attached to nothing and is then put into the graveyard the next time state-based " +
                "actions are checked."
        )
        ruling(
            "2007-05-01",
            "Say Spellweaver Volute's ability triggers, then the enchanted instant card is exiled in response. " +
                "Spellweaver Volute, which is now enchanting nothing, is put into its owner's graveyard as a " +
                "state-based action. When the Volute's ability resolves, it will check its last existence on " +
                "the battlefield and identify the \"enchanted card\" as \"nothing,\" so no copy is created."
        )
        ruling(
            "2007-05-01",
            "Say Spellweaver Volute's ability triggers, then Spellweaver Volute leaves the battlefield in " +
                "response. Then the instant card that was enchanted is removed from the graveyard in response. " +
                "When the Volute's ability resolves, it will check its last existence on the battlefield " +
                "and identify the \"enchanted card\" as that instant card, so the card is copied and controller of the triggered ability may cast it."
        )
    }
}
