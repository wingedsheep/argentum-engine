package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ProtectionScope
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Emrakul, the Aeons Torn
 * {15}
 * Legendary Creature — Eldrazi
 * 15 / 15
 *
 * This spell can't be countered.
 * When you cast this spell, take an extra turn after this one.
 * Flying, protection from spells that are one or more colors, annihilator 6
 * When Emrakul is put into a graveyard from anywhere, its owner shuffles their graveyard into their
 * library.
 *
 * Modeling notes:
 *  - "Protection from spells that are one or more colors" is [ProtectionScope.ColoredSpells]: a
 *    colored spell can't target it and its damage is prevented, but a colorless spell can target
 *    it, and a colored permanent (no longer a spell) can block it or enchant it.
 *  - The extra turn is a *cast* trigger (`Triggers.self.isCast()`), resolving before Emrakul.
 *  - Annihilator is a display-only [KeywordAbility.Numeric] lowered by hand, as on Ulamog.
 */
val EmrakulTheAeonsTorn = card("Emrakul, the Aeons Torn") {
    manaCost = "{15}"
    colorIdentity = ""
    typeLine = "Legendary Creature — Eldrazi"
    power = 15
    toughness = 15
    oracleText = "This spell can't be countered.\n" +
        "When you cast this spell, take an extra turn after this one.\n" +
        "Flying, protection from spells that are one or more colors, annihilator 6\n" +
        "When Emrakul is put into a graveyard from anywhere, its owner shuffles their graveyard into their library."

    cantBeCountered = true

    triggeredAbility {
        trigger = Triggers.self.isCast()
        effect = Effects.TakeExtraTurn()
        description = "When you cast this spell, take an extra turn after this one."
    }

    keywords(Keyword.FLYING)

    keywordAbility(KeywordAbility.Protection(ProtectionScope.ColoredSpells))

    keywordAbility(KeywordAbility.annihilator(6))

    // Annihilator 6 — the lowering of the display-only keyword ability above.
    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Sacrifice(
            GameObjectFilter.Permanent,
            6,
            EffectTarget.PlayerRef(Player.DefendingPlayer)
        )
        description = "Annihilator 6"
    }

    triggeredAbility {
        triggerZone = Zone.GRAVEYARD
        trigger = Triggers.self.changesZone(to = Zone.GRAVEYARD)
        effect = Patterns.Library.shuffleGraveyardIntoLibrary(EffectTarget.PlayerRef(Player.OwnerOfSource))
        description = "When Emrakul is put into a graveyard from anywhere, its owner shuffles their graveyard into their library."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "4"
        artist = "Mark Tedin"
        imageUri = "https://cards.scryfall.io/normal/front/6/7/67600383-bbb8-411c-b8e6-2296650bc747.jpg?1783942013"
        ruling("2018-12-07", "Emrakul's second ability triggers as you cast it, and that ability resolves before the spell itself. It resolves even if that spell is somehow removed from the stack.")
        ruling("2018-12-07", "\"Colored spells\" is not synonymous with \"colored cards.\" For example, even though creatures are spells when they're cast, they're not spells when they're on the battlefield and can block Emrakul; and triggered abilities of permanents entering the battlefield (such as that of Banishing Light) can target it.")
        ruling("2018-12-07", "Emrakul can't be the target of colored Aura spells, but colored Auras can be put onto the battlefield enchanting it.")
    }
}
