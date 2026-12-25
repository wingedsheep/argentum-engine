package com.wingedsheep.mtg.sets.definitions.otc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SmirkingSpelljacker = card("Smirking Spelljacker") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Djinn Wizard Rogue"
    power = 3
    toughness = 3
    oracleText = "Flash\n" +
        "Flying\n" +
        "When this creature enters, exile target spell an opponent controls.\n" +
        "Whenever this creature attacks, if a card is exiled with it, you may cast the exiled card without " +
        "paying its mana cost."

    keywords(Keyword.FLASH, Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        target(TargetFilter.SpellOnStack.opponentControls())
        effect = Effects.ExileTargetSpell(linkToSource = true)
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        interveningIf = Conditions.LinkedExiledCardMatches(GameObjectFilter.Any)
        effect = Effects.Pipeline {
            castOneForFree(gather(CardSource.FromLinkedExile()))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "16"
        artist = "Borja Pindado"
        imageUri = "https://cards.scryfall.io/normal/front/0/1/01d1e394-1b0c-4b40-ba85-f55973703d41.jpg?1783911967"
        ruling("2024-04-12", "If you cast a spell “without paying its mana cost,” you can’t choose to cast it for any alternative costs. You can, however, pay additional costs, such as kicker costs. If the spell has any mandatory additional costs, those must be paid to cast the spell.")
        ruling("2024-04-12", "Spells that can’t be countered can still be exiled by Smirking Spelljacker’s triggered ability. They won’t resolve.")
        ruling("2024-04-12", "If the spell you cast has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2024-04-12", "You choose whether to cast the exiled card as Smirking Spelljacker’s last ability resolves. If you do, you do so as part of the resolution of that ability. You can’t wait to cast it later in the turn. Timing restrictions based on the card’s types are ignored.")
        ruling("2024-04-12", "If you cast a card exiled with Smirking Spelljacker, it will go to the stack. From there, it will likely go to the battlefield or back to its owner’s graveyard. Even if it returns to exile, it will no longer be exiled with Smirking Spelljacker, so you can’t cast it again.")
    }
}
