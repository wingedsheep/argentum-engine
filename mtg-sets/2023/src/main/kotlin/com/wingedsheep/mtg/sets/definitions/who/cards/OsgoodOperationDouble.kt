package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Supertype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.CopyExceptions
import com.wingedsheep.sdk.scripting.effects.ManaRestriction
import com.wingedsheep.sdk.scripting.events.SpellCastPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val OsgoodOperationDouble = card("Osgood, Operation Double") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Alien Shapeshifter"
    power = 2
    toughness = 2
    oracleText = "When you cast this spell, create a token that's a copy of it, except it isn't legendary.\n" +
        "{T}: Add {C}. Spend this mana only to cast an artifact spell or activate an ability of an artifact.\n" +
        "Paradox — Whenever you cast a spell from anywhere other than your hand, investigate. (Create a " +
        "Clue token. It's an artifact with \"{2}, Sacrifice this token: Draw a card.\")"

    triggeredAbility {
        trigger = Triggers.self.isCast()
        effect = Effects.CreateTokenCopyOfTarget(EffectTarget.TriggeringEntity, exceptions = CopyExceptions(removedSupertypes = setOf(Supertype.LEGENDARY)))
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1, ManaRestriction.CardTypeSpellsOrAbilitiesOnly(CardType.ARTIFACT, allowAbilities = true))
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    triggeredAbility {
        trigger = Triggers.you.casts(requires = setOf(SpellCastPredicate.CastFromZoneOtherThan(Zone.HAND)))
        effect = Effects.Investigate()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "191"
        artist = "Justyna Dura"
        imageUri = "https://cards.scryfall.io/normal/front/d/1/d180a882-84d9-4e38-8aed-1fc6ecd1df72.jpg?1783914609"
        ruling("2023-10-13", "A triggered ability that triggers when a spell is cast from anywhere other than your hand, such as that of The Thirteenth Doctor, functions only on the battlefield, so it doesn't trigger when you cast that spell from a zone other than your hand.")
        ruling("2023-10-13", "An instant or sorcery that counts how many spells you've cast from anywhere other than your hand, such as Surge of Brilliance, counts itself if it was cast from a zone other than your hand.")
        ruling("2023-10-13", "If a spell or ability allows you to copy a spell on the stack but doesn't specify that the spell is cast, that spell wasn't cast and won't be counted by paradox abilities. However, if a spell or ability allows you to cast a copy of a spell, that spell will be counted for paradox abilities.")
        ruling("2023-10-13", "Paradox abilities count any spells cast from zones other than your hand. These are usually spells cast from exile, the graveyard, or the command zone. They also count spells cast from outside the game, such as spells cast with Wish or Garth One-Eye's ability.")
    }
}
