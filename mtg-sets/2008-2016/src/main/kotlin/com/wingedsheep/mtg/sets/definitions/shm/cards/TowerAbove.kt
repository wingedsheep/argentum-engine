package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Tower Above
 * {2/G}{2/G}{2/G}
 * Sorcery
 *
 * ({2/G} can be paid with any two mana or with {G}. This card's mana value is 6.)
 * Until end of turn, target creature gets +4/+4 and gains trample, wither, and "When this creature
 * attacks, target creature blocks it this turn if able."
 *
 * - The granted trigger's "it" is the creature that gained it — [Effects.ForceBlock]'s default
 *   attacker, the ability's own source. Any creature may be targeted (ruling); one that can't block
 *   the attacker leaves the requirement inert.
 */
val TowerAbove = card("Tower Above") {
    manaCost = "{2/G}{2/G}{2/G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "({2/G} can be paid with any two mana or with {G}. This card's mana value is 6.)\n" +
        "Until end of turn, target creature gets +4/+4 and gains trample, wither, and \"When this creature attacks, " +
        "target creature blocks it this turn if able.\" (It deals damage to creatures in the form of -1/-1 counters.)"

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(4, 4, t) then
            Effects.GrantKeyword(Keyword.TRAMPLE, t) then
            Effects.GrantKeyword(Keyword.WITHER, t) then
            Effects.GrantTriggeredAbility(
                ability = grantedTriggeredAbility {
                    trigger = Triggers.self.attacks()
                    val blocker = target(TargetFilter.Creature)
                    effect = Effects.ForceBlock(blocker)
                },
                target = t
            )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "131"
        artist = "Thomas Denmark"
        imageUri = "https://cards.scryfall.io/normal/front/5/0/50cc1e47-3786-4ba9-b837-bf5b43323135.jpg?1783942740"
        ruling(
            "2008-05-01",
            "A card with monocolored hybrid mana symbols in its mana cost has a mana value equal to the highest possible cost it could be cast for. Its mana value never changes. Thus, Tower Above has a mana value of 6, even if you spend {G}{G}{G} to cast it."
        )
        ruling(
            "2008-05-01",
            "If a cost includes more than one monocolored hybrid mana symbol, you can choose a different way to pay for each symbol. For example, you can pay for Tower Above by spending {G}{G}{G}, {2}{G}{G}, {4}{G}, or {6}."
        )
        ruling(
            "2008-05-01",
            "When the creature affected by Tower Above attacks, you can target any creature on the battlefield with the triggered ability. However, if the creature you target can't block the creature affected by Tower Above (for example, because the attacking creature has flying and the other one doesn't, or because both creatures are controlled by the same player), the triggered ability does nothing. In that case, the creature you targeted is free to block whichever creature its controller chooses, or block no creatures at all."
        )
    }
}
