package com.wingedsheep.mtg.sets.definitions.otc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.ExiledSpellRider
import com.wingedsheep.sdk.scripting.events.SpellCastPredicate

val ForgersFoundry = card("Forger's Foundry") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Artifact"
    oracleText = "{T}: Add {U}. When you spend this mana to cast an instant or sorcery spell with mana value 3 or " +
        "less, you may exile that spell instead of putting it into its owner's graveyard as it resolves.\n" +
        "{3}{U}{U}, {T}: You may cast any number of spells from among cards exiled with this artifact " +
        "without paying their mana costs. Activate only as a sorcery."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.BLUE)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    triggeredAbility {
        trigger = Triggers.you.casts(
            GameObjectFilter.InstantOrSorcery.manaValueAtMost(3),
            requires = setOf(SpellCastPredicate.PaidWithManaFromSource)
        )
        optional = true
        effect = Effects.MarkSpellExileOnResolve(ExiledSpellRider.LINK_TO_SOURCE)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}{U}{U}"), Costs.Tap)
        effect = Effects.Pipeline {
            val exiled = gather(CardSource.FromLinkedExile())
            run(Effects.CastAnyNumberFromCollectionWithoutPayingCost(exiled))
        }
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "14"
        artist = "Rockey Chen"
        imageUri = "https://cards.scryfall.io/normal/front/1/6/16c32c5a-e011-4729-a4a0-b2deac7d5056.jpg?1783911969"
        ruling("2024-04-12", "The delayed triggered ability will trigger whether Forger's Foundry is still on the battlefield or not.")
        ruling("2024-04-12", "If you cast a spell \"without paying its mana cost,\" you can't choose to cast it for any alternative costs. You can, however, pay additional costs, such as kicker costs. If the spell has any mandatory additional costs, those must be paid to cast the spell.")
        ruling("2024-04-12", "If a spell you cast has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2024-04-12", "When casting an instant or sorcery spell with {X} in its mana cost using the mana added by Forger's Foundry, use the value of X chosen when you cast that spell to determine whether or not the delayed triggered ability triggers.")
        ruling("2024-04-12", "The mana added by Forger's Foundry can be spent on anything, not just instant and sorcery spells with mana value 3 or less.")
        ruling("2024-04-12", "You choose which spells (if any) to cast as Forger's Foundry's last ability resolves. If you do, you do so as part of the resolution of that ability. You can't wait to cast them later in the turn.")
        ruling("2024-04-12", "You cast the spells one at a time as Forger's Foundry's last ability is resolving, choosing modes, targets, and so on. The last spell you cast will be the first one to resolve. Ignore timing restrictions based on the cards' types. Other timing restrictions, such as \"Cast [this spell] only during combat,\" must be followed.")
    }
}
