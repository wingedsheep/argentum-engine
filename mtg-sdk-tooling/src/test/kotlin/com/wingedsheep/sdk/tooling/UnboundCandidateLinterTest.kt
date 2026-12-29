package com.wingedsheep.sdk.tooling

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PlayersCantCastSpells
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.TargetPlayer
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize

class UnboundCandidateLinterTest : FunSpec({

    fun findings(card: CardDefinition) =
        CardLinter.lint(card).filterIsInstance<CardValidationError.UnboundCandidate>()

    fun highestLifeOf(player: Player) = card("Test Highest Life") {
        typeLine = "Sorcery"
        spell {
            effect = Effects.GainLife(
                DynamicAmounts.greatestAmongPlayers(DynamicAmounts.lifeTotal(player), Player.EachOpponent)
            )
        }
    }

    test("a comparison across players that names the candidate is flagged; naming you is not") {
        findings(highestLifeOf(Player.Candidate)) shouldHaveSize 1
        findings(highestLifeOf(Player.You)).shouldBeEmpty()
    }

    test("a target restriction, a filter's cap and a casting ban each bind the candidate") {
        findings(card("Test Restriction") {
            typeLine = "Sorcery"
            spell {
                val player = target(TargetPlayer(restriction = Conditions.candidateHasMostLife()))
                effect = Effects.LoseLife(1, player)
            }
        }).shouldBeEmpty()
        findings(card("Test Cap") {
            typeLine = "Instant"
            spell {
                val creature = target(TargetFilter(GameObjectFilter.Creature.manaValueAtMostDynamic(
                    DynamicAmounts.cardsInYourGraveyard(Player.Candidate)
                )))
                effect = Effects.Destroy(creature)
            }
        }).shouldBeEmpty()
        findings(card("Test Ban") {
            typeLine = "Enchantment"
            staticAbility {
                ability = PlayersCantCastSpells(
                    affected = Player.EachOpponent,
                    condition = Conditions.PlayerAttackedPlayer(attacker = Player.Candidate)
                )
            }
        }).shouldBeEmpty()
    }
})
