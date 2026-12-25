package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheDestinedBlackMage = card("The Destined Black Mage") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Human Wizard"
    power = 3
    toughness = 2
    oracleText = "Deathtouch\n" +
        "{B}, {T}: Another target creature you control gains deathtouch until end of turn.\n" +
        "Whenever you cast a noncreature spell, The Destined Black Mage deals 1 damage to each opponent. " +
        "If you have a full party, it deals 3 damage to each opponent instead."

    keywords(Keyword.DEATHTOUCH)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{B}"), Costs.Tap)
        val t = target(TargetFilter.OtherCreatureYouControl)
        effect = Effects.GrantKeyword(Keyword.DEATHTOUCH, t)
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Noncreature)
        effect = Effects.If(Conditions.FullParty(),
            Effects.DealDamage(3, EffectTarget.PlayerRef(Player.EachOpponent)),
            Effects.DealDamage(1, EffectTarget.PlayerRef(Player.EachOpponent))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "447"
        artist = "David Rapoza"
        imageUri = "https://cards.scryfall.io/normal/front/c/b/cbba90d0-c45e-4ef1-ba0e-a2160533e27f.jpg?1783904654"
        ruling("2025-10-02", "To determine \"the number of creatures in your party,\" check whether you control a Cleric, whether you control a Rogue, whether you control a Warrior, and whether you control a Wizard. The number is the total number of those checks to which you answered yes. Each creature you control can be counted for only one of those checks.")
        ruling("2025-10-02", "Some cards refer to you having a \"full party.\" This is true if the number of creatures in your party is four.")
        ruling("2025-10-02", "If a creature has more than one party creature type, and there are multiple ways to count that creature that could result in a different number of creatures in your party, the highest such number is used. For example, if you control a Cleric and a Cleric Wizard, the number of creatures in your party is two. You can't choose to have it be just one by counting the Cleric Wizard first as a Cleric.")
        ruling("2025-10-02", "The Destined Black Mage's last ability resolves before the spell that caused it to trigger. It resolves even if that spell is countered or otherwise leaves the stack.")
    }
}
